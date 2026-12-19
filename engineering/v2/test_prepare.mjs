// Chỉ gọi bước chuẩn bị của trình phát hành đã được tách vào thư mục thử riêng.
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { prepare, SupersededRelease } from './scripts/release-bundle.mjs';

const cwd = join(process.cwd(), 'project');
const env = { ...process.env, GIT_ALLOW_PROTOCOL: 'file', GIT_TERMINAL_PROMPT: '0' };
const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
const file = name => readFileSync(join(cwd, name), 'utf8');
assert.equal(env.GIT_ALLOW_PROTOCOL, 'file');
assert.equal(git('remote', 'get-url', 'origin'), join(process.cwd(), 'local.git'));
const version = JSON.parse(file('patches-list.json')).version;
const channel = version.includes('-dev.') ? 'dev' : 'main';
env.GITHUB_REPOSITORY = 'k4z3x0r/kazexor-patches';
env.GITHUB_REF = 'refs/heads/' + channel;
env.GITHUB_SHA = git('rev-parse', 'HEAD');
const invoke = (v, settings = env) => prepare({}, {
  cwd, env: settings, branch: { name: channel }, nextRelease: { version: v },
});
const inputs = ['patches-list.json', 'README.md', 'PATCHES.md', 'gradle.properties'];
const before = inputs.map(file);
const manifestExists = existsSync(join(cwd, 'patches-bundle.json'));
const manifestBefore = manifestExists ? file('patches-bundle.json') : null;
assert.throws(() => invoke(version, { ...env, GITHUB_SHA: '0'.repeat(40) }), /checkout differs/);
assert.throws(() => invoke(channel === 'dev' ? '2.0.0' : '2.0.0-dev.1'), /Invalid release version/);
assert.throws(() => invoke('../invalid'), /Invalid release version/);
assert.deepEqual(inputs.map(file), before);
assert.equal(git('tag', '--list'), '');
assert.equal(existsSync(join(cwd, 'patches-bundle.json')), manifestExists);
if (manifestExists) assert.equal(file('patches-bundle.json'), manifestBefore);
invoke(version);
assert.deepEqual(inputs.slice(0, 3).map(file), before.slice(0, 3));
assert.equal(file('gradle.properties'), before[3].replace(/^version[ \t]*=.*$/m, 'version = ' + version));
assert.equal(git('rev-parse', 'HEAD'), env.GITHUB_SHA);
assert.equal(git('tag', '--list'), '');
assert.equal(existsSync(join(cwd, 'patches-bundle.json')), manifestExists);
if (manifestExists) assert.equal(file('patches-bundle.json'), manifestBefore);
git('commit', '--allow-empty', '-m', 'Local concurrency check');
git('push', '-q', 'origin', 'HEAD:' + env.GITHUB_REF);
git('switch', '--detach', env.GITHUB_SHA);
assert.throws(() => invoke(version), SupersededRelease);
console.log('PASS: local preparation, catalog equality, wrong SHA, channel, input and moved branch');
