# Next Actionable Engineering Tasks (`NEXT_ACTION.md`)

Updated: `2026-12-11T23:52:28Z`

1. **Publish Verified TITAN Cycle (`dev` -> Reviewed Automatic `dev -> main` PR):**
   - Push verified commit to `origin/dev`, confirm `dev CI`, `dev Release`, `CodeQL`, and `Open a PR to main` are 100% GREEN.
   - Promote via the automatic `dev -> main` PR with `--match-head-commit` protection (documented urgent hotfix restoring red `main CI` + fixing `#84` live Maps X0R location bug).
   - Verify `main CI`, `main Release`, published `.mpp` SHA-256, `patches-bundle.json`, and `patches-list.json` post-release.
2. **Community Issue Updates (`#84`, `#85`):**
   - Post factual, verified release comments on `#84` and `#85` citing the published stable tag, root cause, fix, and SHA-256, keeping issues open until reporters confirm on their devices (`SM-S928B` Android 17).
3. **Next Engineering Cycle Backlog:**
   - Validate non-root unrooted OEM behavior on Android 16/17 hardware when available.
   - Track Dependabot updates for `semantic-release` transitive npm high advisories (`B02`).
