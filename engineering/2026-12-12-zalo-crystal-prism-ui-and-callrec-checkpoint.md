# 2026-12-12 Zalo Crystal Prism Glass UI Unification & Call Recording Chat-Timeline v2 Checkpoint

## Summary
- **Branch:** `dev`
- **Scope:**
  1. Unified **Crystal Prism Glass** optical pipeline (`CrystalGlassRimDrawable`, `resolveSurfaceCrystalBlurDp`, `resolveSurfaceCrystalRefractDp`, `resolveSurfaceCrystalDispersion`, `resolveSurfaceCrystalTintArgb`) across all Zalo glass surfaces: top Search pill + circular QR/`+` action buttons (`LiquidGlassNav`), Inbox Filter Tab Dock (`InboxTabDock`), 3-piece Chat Header & Composer (`ChatScreenGlass`), Conversation Long-Press Menu (`ConversationGlass`), and Android 12+ `FLAG_BLUR_BEHIND` hardware blur behind the floating Call Recording Chat Sheet (`RecordingLibrary`).
  2. Fixed Light-Mode underlay Z-order regression in `LiquidGlassNav.applyHeaderLook` by enforcing `elevation = 0f` on child-index-0 underlay glass lenses so search text, magnifying glass, QR, and `+` icons never get occluded.
  3. Upgraded `InboxTabDock` to clean iOS 26 segmented crystal style: auto-fit `WRAP_CONTENT` tabs (`64dp..128dp`), borderless pastel whisper + `5.6dp` colored jewel dots for unselected custom tags, vibrant Zalo-blue active sliding capsule, and vertical hairline separator before `+`.
  4. Added subtle sapphire-ice light-mode inner wash on active bottom-dock water droplet (`CrystalGlassRimDrawable`).
  5. Completed v2 Flagship Chat-Timeline Call Recording Viewer (`CallWaveformView` 28-bar interactive scrubber, `CallBubbleDrawables` vector icons & luminous Play/Pause orb, `RecordingLibrary` floating rounded chat sheet, asymmetric bubble tails, side-floating Share orb, and contextual tray).

## Verification Ledger
| Check | Result | Details |
| :--- | :--- | :--- |
| `:extensions:zalo:testDebugUnitTest` | `PASS` | Includes `GlassConfigTest` (unified crystal surface optics), `InboxFilterTest`, `CallRecordingIndexTest`, `RecordingLibraryUiRobolectricTest` |
| `:patches:test` | `PASS` | All Kotlin patch & sync tests passed |
| `:patches:checkAndroidApi` | `PASS` | AnimalSniffer Android API 26 clean |
| `:patches:buildAndroid` | `PASS` | R8 minify + `.mpe` + `patches-1.115.2-dev.1.mpp` |
| `provenance_attribution_gate.py --strict` | `PASS` | `errors=0 warnings=0` |
| `portfolio_quality_gate.py --strict-warnings` | `PASS` | `blockers=0 warnings=0` |
| Morphe CLI `--validate` + `zipalign -p 4` + `apksigner verify` | `PASS` | 56/56 patches applied on stock Zalo `26.12.01`; local test cert SHA-256 `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`; signed clone APK SHA-256 `F41DDF5ADE8E7D633C822C3AEED0C8712BBE208D007E5204C637C0EE693F2844` |
| Physical Device (`49d8c506`, Xiaomi `22081212G`, Android 15, `com.zing.zalo.clone`) | `PASS` | Live screenshots verified: Light Mode main inbox (search pill, QR/`+`, auto-fit filter bar, bottom dock sapphire droplet), `My Documents` 3-piece glass chat header & composer, and long-press crystal context menu with `Cuộc gọi ghi âm` row |
| Physical Device Dark Mode Visual Check | `MANUAL_TEST_REQUIRED` | Device Zalo clone uses internal Light theme override; verify in-app Dark theme switch directly on device |
