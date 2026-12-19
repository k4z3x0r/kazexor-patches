// Source: https://github.com/MorpheApp/morphe-patches-template/blob/2ec9a267f653095ecc41b9058766f904ad86c51e/.releaserc
// Modified by https://github.com/k4z3x0r/kazexor-patches
// 2026-12-19 · Kế thừa trình tự cập nhật sau công bố từ successCmd, triển khai lại bằng Node.
import { createHash } from 'node:crypto';
import { execFileSync } from 'node:child_process';
import { appendFileSync, copyFileSync, existsSync, readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

export class SupersededRelease extends Error {}

export function verifyReleaseHead({ cwd, env, branch }) {
  const ref = 'refs/heads/' + branch.name;
  if (env.GITHUB_REF !== ref || !/^[a-f0-9]{40}$/.test(env.GITHUB_SHA ?? '')) {
    throw new Error('Missing or mismatched release ref and SHA');
  }
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  if (git('rev-parse', 'HEAD') !== env.GITHUB_SHA) {
    throw new Error('The checkout differs from the tested commit');
  }
  const [remote, remoteRef] = git('ls-remote', '--exit-code', '--refs', 'origin', ref).split('\t');
  if (remoteRef !== ref || !/^[a-f0-9]{40}$/.test(remote)) {
    throw new Error('Invalid response from the release remote');
  }
  if (remote !== env.GITHUB_SHA) {
    throw new SupersededRelease(`Skipping ${env.GITHUB_SHA}. ${ref} now points to ${remote}.`);
  }
}

export function prepare(_, { cwd, env, nextRelease: { version }, branch }) {
  verifyReleaseHead({ cwd, env, branch });
  if (!['main', 'dev'].includes(branch.name) || !/^\d+\.\d+\.\d+(?:-dev\.\d+)?$/.test(version)
      || version.includes('-dev.') !== (branch.name === 'dev')) {
    throw new Error('Invalid release version or branch');
  }
  const file = name => readFileSync(join(cwd, name), 'utf8');
  const catalog = file('patches-list.json');
  const versions = file('gradle.properties').match(/^version[ \t]*=.*$/gm);
  if (versions?.length !== 1 || versions[0].split('=')[1].trim() !== version ||
      JSON.parse(catalog).version !== version || JSON.parse(file('docs/provenance-registry.json')).version !== version) {
    throw new Error('Release version differs from reviewed candidate');
  }
  const python = process.platform === 'win32' ? 'python' : 'python3';
  const unsigned = { ...env };
  delete unsigned.MORPHE_SIGNING_KEY;
  const opts = { cwd, env: unsigned, stdio: 'inherit' };
  const build = ['clean', 'buildAndroid', ':patches:test', ':patches:generatePatchesList',
    '--dependency-verification', 'strict', '--no-daemon', '--no-build-cache'];
  if (process.platform === 'win32') execFileSync('sh', ['./gradlew', ...build], opts);
  else execFileSync('./gradlew', build, opts);
  if (file('patches-list.json') !== catalog) throw new Error('Generated catalog differs from reviewed candidate');
  const production = env.GITHUB_ACTIONS === 'true';
  execFileSync(python, ['scripts/provenance_attribution_gate.py', '--strict',
    ...(production ? ['--release'] : [])], opts);
  const bundle = join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp');
  const tested = JSON.parse(file('engineering/validation.json')).bundle;
  if (createHash('sha256').update(readFileSync(bundle)).digest('hex') !== tested) {
    throw new Error('Unsigned bundle differs from reviewed candidate');
  }
  if (production) {
    verifyReleaseHead({ cwd, env, branch });
    if (!env.MORPHE_SIGNING_KEY || !file('morphe-signing.pub').trim()) throw new Error('Missing signing identity');
    copyFileSync(bundle, join(cwd, 'verified-unsigned.tmp'));
    execFileSync('./gradlew', [...build, '--offline'], { cwd, env, stdio: 'inherit' });
    execFileSync(python, ['scripts/verify_signed.py', bundle, 'verified-unsigned.tmp'], opts);
    if (file('patches-list.json') !== catalog) throw new Error('Catalog changed during signing');
    preparedDigest = createHash('sha256').update(readFileSync(bundle)).digest('hex');
  }
  verifyReleaseHead({ cwd, env, branch });
}

let preparedDigest;

export function publish(_, { cwd, env, nextRelease: { version } }) {
  const file = join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp');
  const check = () => {
    if (!preparedDigest || createHash('sha256').update(readFileSync(file)).digest('hex') !== preparedDigest) {
      throw new Error('Unverified release bundle');
    }
  };
  check();
  execFileSync('./gradlew', ['publish', '-q', '--dependency-verification', 'strict'], { cwd, env, stdio: 'inherit' });
  check();
}

export function recordRelease(state, release, commit, bytes, branch, pr = null) {
  const tag = release.tag_name;
  const name = 'patches-' + tag.slice(1) + '.mpp';
  const asset = release.assets.find(item => item.name === name);
  const sha = createHash('sha256').update(bytes).digest('hex');
  if (!/^v\d+\.\d+\.\d+(-dev\.\d+)?$/.test(tag) || !['main', 'dev'].includes(branch)
      || tag.includes('-dev.') !== (branch === 'dev') || release.prerelease !== (branch === 'dev')
      || !/^[a-f0-9]{40}$/.test(commit) || !release.published_at || release.draft
      || !asset || !bytes.length || asset.size !== bytes.length || asset.digest !== 'sha256:' + sha) {
    throw new Error('Release channel, tag or asset digest mismatch');
  }
  const entry = {
    version: tag, tag, commit_sha: commit, published_utc: release.published_at,
    url: release.html_url, asset_name: name, asset_size_bytes: bytes.length,
    asset_sha256: sha, status: branch === 'dev' ? 'PUBLISHED_PRERELEASE' : 'PUBLISHED_STABLE',
  };
  state.updated_utc = release.published_at;
  if (branch === 'main') state.latest_stable_release = entry;
  else state.latest_dev_release = entry;
  state.active_dev_cycle = {
    branch: 'dev', status: branch === 'main' ? 'PROMOTED' : 'VALIDATING',
    promotion_policy: state.active_dev_cycle.promotion_policy,
    pull_request: branch === 'dev' ? pr : null,
  };
  return state;
}

// Keep the public download pointer on the previous version until GitHub has published the asset.
export function success(_, { cwd, env, nextRelease, branch }) {
  const { version, gitTag, notes } = nextRelease;
  if (gitTag !== 'v' + version || !/^\d+\.\d+\.\d+(?:-[\w.-]+)?$/.test(version)) {
    throw new Error('Incomplete bundle metadata');
  }
  // All publish plugins succeeded. A later metadata failure must not skip provenance.
  if (env.GITHUB_OUTPUT) {
    appendFileSync(env.GITHUB_OUTPUT,
      'new_release_published=true\nnew_release_git_tag=' + gitTag + '\nversion=' + version + '\n');
  }
  const manifest = {
    created_at: new Date().toISOString().slice(0, 19),
    description: notes.trim(),
    download_url: 'https://github.com/' + env.GITHUB_REPOSITORY + '/releases/download/' +
      gitTag + '/patches-' + version + '.mpp',
    signature_download_url: '',
    version,
  };
  const key = join(cwd, 'morphe-signing.pub');
  if (existsSync(key)) manifest.public_key = readFileSync(key, 'utf8').trim();
  writeFileSync(join(cwd, 'patches-bundle.json'), JSON.stringify(manifest, null, 2) + '\n');
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  const files = ['patches-bundle.json'];
  const statePath = 'engineering/RELEASE_STATE.json';
  if (existsSync(join(cwd, statePath))) {
    const api = path => JSON.parse(execFileSync('gh', ['api', 'repos/' + env.GITHUB_REPOSITORY + '/' + path],
      { cwd, env, encoding: 'utf8', maxBuffer: 4 * 1024 * 1024, timeout: 30000 }));
    const release = api('releases/tags/' + gitTag);
    if (release.tag_name !== gitTag) throw new Error('Unexpected published tag');
    const bytes = readFileSync(join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp'));
    const state = JSON.parse(readFileSync(join(cwd, statePath), 'utf8'));
    const pr = branch.name === 'dev'
      ? api('pulls?state=open&base=main&head=' + env.GITHUB_REPOSITORY.split('/')[0] + ':dev')[0]?.html_url ?? null
      : null;
    recordRelease(state, release, git('rev-parse', gitTag + '^{commit}'), bytes, branch.name, pr);
    writeFileSync(join(cwd, statePath), JSON.stringify(state, null, 2) + '\n');
    files.push(statePath);
  }
  git('add', '--', ...files);
  if (git('diff', '--cached', '--name-only', '--', ...files)) {
    git('commit', '-m', 'chore: Publish ' + gitTag + ' in patches-bundle.json [skip ci]', '--', ...files);
    // Gradle may leave tracked build outputs dirty. Keep them out of the manifest commit.
    git('pull', '--rebase', '--autostash', 'origin', branch.name);
    git('push', 'origin', 'HEAD:refs/heads/' + branch.name);
  }
  if (branch.name === 'main') {
    // Preserve any new dev commits. A concurrent push must fail safely, never rewrite dev.
    const published = git('rev-parse', 'HEAD');
    git('fetch', 'origin', 'dev');
    const dev = git('rev-parse', 'FETCH_HEAD');
    // Merge committed trees only. Never switch a dirty release checkout to dev.
    const tree = git('merge-tree', '--write-tree', dev, published);
    const merged = git('commit-tree', tree, '-p', dev, '-p', published,
      '-m', 'chore: sync ' + gitTag + ' to dev [skip ci]');
    git('push', 'origin', merged + ':refs/heads/dev');
  }
}
