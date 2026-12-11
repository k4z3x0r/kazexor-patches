/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/NetflixFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Modular 30-patch Netflix Studio & Feature catalog (71 internal modules, 0 feature loss)

package app.zaxor.patches.netflix

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.ads.blockUmaPopupsPatch
import app.zaxor.patches.netflix.ads.declutterHomeFeedPatch
import app.zaxor.patches.netflix.ads.disableSmartDownloadsPatch
import app.zaxor.patches.netflix.ads.hideGamesRowsPatch
import app.zaxor.patches.netflix.ads.hidePauseAdsPatch
import app.zaxor.patches.netflix.ads.hidePlayerButtonsPatch
import app.zaxor.patches.netflix.ads.hideRatingPromptPatch
import app.zaxor.patches.netflix.ads.muteFeedTrailersPatch
import app.zaxor.patches.netflix.ads.removeNavTabsPatch
import app.zaxor.patches.netflix.ads.skipAdsPatch
import app.zaxor.patches.netflix.appearance.amoledDarkThemePatch
import app.zaxor.patches.netflix.appearance.appRefreshRatePatch
import app.zaxor.patches.netflix.appearance.autoSelectProfilePatch
import app.zaxor.patches.netflix.appearance.customBrowseFontScalePatch
import app.zaxor.patches.netflix.appearance.disableHapticFeedbackPatch
import app.zaxor.patches.netflix.appearance.doubleBackExitPatch
import app.zaxor.patches.netflix.appearance.enableSplitScreenPatch
import app.zaxor.patches.netflix.appearance.grayscaleBrowseModePatch
import app.zaxor.patches.netflix.appearance.hiddenCategoriesPatch
import app.zaxor.patches.netflix.appearance.skipStartupSplashPatch
import app.zaxor.patches.netflix.appearance.storageArtworkCleanerPatch
import app.zaxor.patches.netflix.appearance.thermalPlaybackGovernorPatch
import app.zaxor.patches.netflix.appearance.unlockCatalogLanguagesPatch
import app.zaxor.patches.netflix.appearance.watchTimeGuardPatch
import app.zaxor.patches.netflix.appearance.watchlistNotesPatch
import app.zaxor.patches.netflix.playback.audioChannelBalancePatch
import app.zaxor.patches.netflix.playback.audioVolumeBoostPatch
import app.zaxor.patches.netflix.playback.autoPauseNoisyPatch
import app.zaxor.patches.netflix.playback.autoSkipPatch
import app.zaxor.patches.netflix.playback.backgroundPlaybackPatch
import app.zaxor.patches.netflix.playback.cinemaNightFilterPatch
import app.zaxor.patches.netflix.playback.customControlsTimeoutPatch
import app.zaxor.patches.netflix.playback.customHoldSpeedPatch
import app.zaxor.patches.netflix.playback.customSeekStepPatch
import app.zaxor.patches.netflix.playback.customSubtitleStylePatch
import app.zaxor.patches.netflix.playback.defaultVideoZoomPatch
import app.zaxor.patches.netflix.playback.disableAutoplayPatch
import app.zaxor.patches.netflix.playback.disablePauseTimeoutPatch
import app.zaxor.patches.netflix.playback.disablePostPlayShrinkPatch
import app.zaxor.patches.netflix.playback.earHealthGuardPatch
import app.zaxor.patches.netflix.playback.enablePictureInPicturePatch
import app.zaxor.patches.netflix.playback.expandedPlaybackSpeedPatch
import app.zaxor.patches.netflix.playback.hideContentAdvisoryPatch
import app.zaxor.patches.netflix.playback.highContrastSubtitleBoxPatch
import app.zaxor.patches.netflix.playback.horizontalSwipeSeekPatch
import app.zaxor.patches.netflix.playback.keepBrightnessPatch
import app.zaxor.patches.netflix.playback.keepScreenAwakePatch
import app.zaxor.patches.netflix.playback.offlineDownloadTweaksPatch
import app.zaxor.patches.netflix.playback.perDeviceAudioProfilesPatch
import app.zaxor.patches.netflix.playback.playerABLoopPatch
import app.zaxor.patches.netflix.playback.playerOrientationPatch
import app.zaxor.patches.netflix.playback.playerSwipeGesturesPatch
import app.zaxor.patches.netflix.playback.playerTouchLockPatch
import app.zaxor.patches.netflix.playback.preferredLanguagePatch
import app.zaxor.patches.netflix.playback.removeBitrateCapPatch
import app.zaxor.patches.netflix.playback.respectRotationLockPatch
import app.zaxor.patches.netflix.playback.sceneBookmarksPatch
import app.zaxor.patches.netflix.playback.skipStillWatchingPatch
import app.zaxor.patches.netflix.playback.unlockCodecsAndHdrPatch
import app.zaxor.patches.netflix.playback.volumeKeySeekPatch
import app.zaxor.patches.netflix.privacy.blockPromoNotificationsPatch
import app.zaxor.patches.netflix.privacy.blockTelemetryPatch
import app.zaxor.patches.netflix.privacy.bypassForcedUpdatePatch
import app.zaxor.patches.netflix.privacy.hideDeviceIdentifiersPatch
import app.zaxor.patches.netflix.privacy.netflixAppLockPatch
import app.zaxor.patches.netflix.privacy.sanitizeShareLinksPatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.setup.bypassTamperProtectionPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETTINGS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE

/**
 * Modular 27 composed Netflix Studio & Feature patches (plus 3 standalone patches:
 * Per-app SOCKS5 / HTTP proxy, Custom app name, Disable Play Store auto-updates = 30 total).
 * Surfaces every flagship Netflix engine & lab cleanly with 100% coverage of all 71 internal
 * modules, zero feature loss, Smart Recommended Defaults, and zero external name collisions.
 */

// =========================================================================
// 1. CORE HUB & MAINTENANCE (2)
// =========================================================================

@Suppress("unused")
val netflixCoreHubSuitePatch = patch(
    name = "Netflix X0R Core & libkxguard.so Native Guard",
    description = "Widevine-L1 safe clean-room native launch guard (libkxguard.so 16 KB BTI/PAC) + Aurora X0R v5.1 Spatial Glass Hub (222+ langs, 1-Tap Scenarios, Safe Mode, Hook Health & .kxprof Backup).",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        bypassTamperProtectionPatch,
        netflixSettingsMenuPatch,
    )
}

@Suppress("unused")
val netflixForcedUpdateCacheCleanerPatch = patch(
    name = "Forced-Update Bypass & Artwork Cache Cleaner",
    description = "Bypasses forced version-upgrade walls on patched builds, adds a symlink-safe storage & artwork cache cleaner, and provides 1-Tap Fix Stuck-Load & Soft Reload Netflix (Error 12001).",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        bypassForcedUpdatePatch,
        storageArtworkCleanerPatch,
    )
}

// =========================================================================
// 2. AD-FREE & CLEAN HOME FEED (3)
// =========================================================================

@Suppress("unused")
val netflixAdFreePauseUmaBlockerPatch = patch(
    name = "Ad-Free Video, Pause Ads & UMA Upsell Blocker",
    description = "Skips pre/mid/post-roll video ad breaks, hides pause-screen advertisements, and blocks intrusive UMA promo & upsell popups.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        skipAdsPatch,
        hidePauseAdsPatch,
        blockUmaPopupsPatch,
    )
}

@Suppress("unused")
val netflixCleanHomeGamesTrailersPatch = patch(
    name = "Clean Home Feed, Hide Games & Mute Trailers",
    description = "Declutters noisy Home feed rows (2026 Podcasts, Vertical Clips, cross-row Home Deduplicator & local Keyword Blacklist), adds Anti-Spoiler Episode Blur & Synopsis Guard with 1-tap reveal, hides Netflix Games rows, mutes browse trailers, and suppresses Play Store rating prompts.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        declutterHomeFeedPatch,
        hideGamesRowsPatch,
        muteFeedTrailersPatch,
        hideRatingPromptPatch,
    )
}

@Suppress("unused")
val netflixNavTabsSmartDownloadsAlertsPatch = patch(
    name = "Remove Nav Tabs, Smart Downloads & Promo Alerts",
    description = "Hides unwanted bottom navigation tabs, stops unrequested Smart Downloads, and blocks promotional push notifications & permission nags.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        removeNavTabsPatch,
        disableSmartDownloadsPatch,
        blockPromoNotificationsPatch,
    )
}

// =========================================================================
// 3. PLAYBACK, CODECS, TOOLBOX, GESTURES, AUDIO & SUBTITLES (16)
// =========================================================================

@Suppress("unused")
val netflixAv1HdrDolbyVisionUnlockerPatch = patch(
    name = "AV1, HDR10 & Dolby Vision Codec Unlocker",
    description = "Unlocks hardware AV1, HDR10, Dolby Vision, and AV1 HDR10+ streaming profiles cleanly, plus 1-tap Force SDR (Disable HDR) for dim displays and a live read-only Cinema Stats HUD.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(unlockCodecsAndHdrPatch)
}

@Suppress("unused")
val netflixBitrateOfflineDownloadsPatch = patch(
    name = "Uncapped Cellular Bitrate & Offline Download Tweaks",
    description = "Removes the restrictive 600 kbps cellular bitrate ceiling, adds a voluntary manual bitrate ceiling (0.5–15 Mbps), and unlocks multi-channel surround & offline download improvements.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        removeBitrateCapPatch,
        offlineDownloadTweaksPatch,
    )
}

@Suppress("unused")
val netflixBackgroundPipSplitScreenPatch = patch(
    name = "Background Playback, Always-PiP & Split-Screen",
    description = "Enables background audio playback, optional Auto-Pause on Screen Off, always-available Picture-in-Picture (PiP), and Android split-screen multi-window support.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        backgroundPlaybackPatch,
        enablePictureInPicturePatch,
        enableSplitScreenPatch,
    )
}

@Suppress("unused")
val netflixAutoProfileSkipSplashPatch = patch(
    name = "Auto-Select Profile & Skip Startup Splash",
    description = "Jumps straight into your default Netflix profile on launch and skips the loud startup splash & Tudum animation.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        autoSelectProfilePatch,
        skipStartupSplashPatch,
    )
}

@Suppress("unused")
val netflixSmartSkipStillWatchingPatch = patch(
    name = "Smart Auto-Skip Intros, Recaps & Still-Watching",
    description = "Automatically skips show intros, recaps, and credits, dismisses 'Are you still watching?' prompts, and disables pause timeout.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        autoSkipPatch,
        skipStillWatchingPatch,
        disablePauseTimeoutPatch,
    )
}

@Suppress("unused")
val netflixAutoplayPostPlayAdvisoryPatch = patch(
    name = "Autoplay, Post-Play Credits & Advisory Guard",
    description = "Controls trailer and next-episode autoplay, stops end-credits from shrinking into tiny post-play boxes, and hides content advisory overlays.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        disableAutoplayPatch,
        disablePostPlayShrinkPatch,
        hideContentAdvisoryPatch,
    )
}

@Suppress("unused")
val netflixWatchTimeBingePacerPatch = patch(
    name = "Watch-Time Binge Guard, Sparkline & Bedtime Pacer",
    description = "Tracks local 7-day viewing sparklines and reminds you with gentle binge-session and bedtime pacer alerts (100% on-device).",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(watchTimeGuardPatch)
}

@Suppress("unused")
val netflixPlayerToolboxAbLoopAnkiPatch = patch(
    name = "Player X0R Toolbox, A-B Dialogue & Anki Quote Lab",
    description = "Draggable Spatial Glass in-player toolbox with precision A-B dialogue looping, 1-tap -3s @ 0.75x Language Quote Study Lab + Anki .csv export, per-title profile memory, Watch Wrapped report, OLED Cinema Clock, Bluetooth/Gamepad key mapper, 1-tap Force SDR & [CC/SDH] strip, and 32 scene bookmarks.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerABLoopPatch,
        sceneBookmarksPatch,
    )
}

@Suppress("unused")
val netflixPlaybackSpeedHoldSeekPatch = patch(
    name = "Persistent Playback Speed, Hold-Rate & Seek Steps",
    description = "Expands and remembers playback speed across episodes, customizes press-and-hold speedup rate, and sets exact double-tap seek intervals.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        expandedPlaybackSpeedPatch,
        customHoldSpeedPatch,
        customSeekStepPatch,
    )
}

@Suppress("unused")
val netflixPlayerTimeoutAwakeButtonsPatch = patch(
    name = "Player Controls Timeout, Keep Awake & Hide Buttons",
    description = "Customizes player HUD auto-hide delay, keeps screen awake with end-of-episode sleep timer, and hides cluttered player overlay buttons.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        customControlsTimeoutPatch,
        keepScreenAwakePatch,
        hidePlayerButtonsPatch,
    )
}

@Suppress("unused")
val netflixMxGesturesSwipeVolumeSeekPatch = patch(
    name = "MX Swipe Gestures, Horizontal & Volume-Key Seek",
    description = "Adds MX-style vertical brightness & volume edge swipes with tunable sensitivity (50–180%), Accidental Tap-to-Seek Guard for Compose seekbars, horizontal swipe-to-seek scrubbing, and volume-key long-press seeking (even under Touch Lock).",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerSwipeGesturesPatch,
        horizontalSwipeSeekPatch,
        volumeKeySeekPatch,
    )
}

@Suppress("unused")
val netflixTouchLockZoomRotationPatch = patch(
    name = "Child Touch Lock, Fill-Screen Zoom & Rotation Lock",
    description = "1-tap player touch lock, granular video zoom (100%–135% + Fill), custom orientation lock, system rotation enforcement, and preserved system brightness.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerTouchLockPatch,
        defaultVideoZoomPatch,
        playerOrientationPatch,
        respectRotationLockPatch,
        keepBrightnessPatch,
    )
}

@Suppress("unused")
val netflixCinemaAudioBoostBalanceEarPatch = patch(
    name = "Cinema Audio Boost, Stereo Balance & Ear Guard",
    description = "Hardware LoudnessEnhancer dialogue boost, 5-Band Hardware Cinema EQ Studio (DynamicsProcessing API 28+) & Night DRC, left/right stereo channel balance (-100% to +100%), and safe-listening ear health volume guard.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        audioVolumeBoostPatch,
        audioChannelBalancePatch,
        earHealthGuardPatch,
    )
}

@Suppress("unused")
val netflixPerDeviceAudioNoisyPausePatch = patch(
    name = "Per-Device Audio Profiles & Headphone Auto-Pause",
    description = "Remembers separate audio DSP profiles for Headphones, Speaker, and Bluetooth, and auto-pauses cleanly on headphone disconnect.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        perDeviceAudioProfilesPatch,
        autoPauseNoisyPatch,
    )
}

@Suppress("unused")
val netflixLanguageCatalogRegionLabPatch = patch(
    name = "Default Audio/Sub Language & Unlock Catalog Regions",
    description = "Persists your preferred audio & subtitle languages with automatic Clean Non-SDH track preference, and unlocks hidden catalog audio/subtitle tracks across regions without a VPN.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        preferredLanguagePatch,
        unlockCatalogLanguagesPatch,
    )
}

@Suppress("unused")
val netflixSubtitleStyleWcagBoxPatch = patch(
    name = "Custom Subtitle Styling & WCAG AA Backdrop Box",
    description = "External .srt/.vtt & Dual Subtitles studio, native [CC/SDH] noise cleaner, Xiaomi HyperOS anti-dim guard, OLED HDR Soft Gray / Warm Cream colors, 75% semi-transparent opacity, custom font/size/padding, and a high-contrast WCAG AA backdrop box.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        customSubtitleStylePatch,
        highContrastSubtitleBoxPatch,
    )
}

// =========================================================================
// 4. OLED CINEMA, 120Hz, HIDDEN GENRES & WATCHLIST (4)
// =========================================================================

@Suppress("unused")
val netflixOledCinemaNightGrayscalePatch = patch(
    name = "True-Black OLED Cinema, Night Filter & Grayscale",
    description = "True-black #000000 OLED theme, warm Cinema Night Filter, Dark-Scene Brightness Lift (+15/+30/+45%), extra-dim blackout, plus grayscale late-night browsing mode.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        amoledDarkThemePatch,
        cinemaNightFilterPatch,
        grayscaleBrowseModePatch,
    )
}

@Suppress("unused")
val netflixRefreshThermalFontExitPatch = patch(
    name = "120Hz Refresh Lock, Thermal Governor & Browse Font",
    description = "Locks 60/90/120Hz browse smoothness with thermal-aware playback pacing, custom browse font scale, muted haptics, and double-back exit.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        appRefreshRatePatch,
        thermalPlaybackGovernorPatch,
        customBrowseFontScalePatch,
        disableHapticFeedbackPatch,
        doubleBackExitPatch,
    )
}

@Suppress("unused")
val netflixHiddenGenreCatalogPatch = patch(
    name = "263 Hidden Genre Codes Browser & Surprise Me",
    description = "Explores all 382 secret Netflix micro-genre category codes offline with instant deep-link launch, Surprise Me randomizer, and an Auto-Title 1-tap IMDb / TMDB / SubDL Fansub chip on Movie/Series Details.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(hiddenCategoriesPatch)
}

@Suppress("unused")
val netflixOfflineWatchlistNotesPatch = patch(
    name = "Offline Watchlist & Episode Notes Vault",
    description = "Saves personal watchlists, ratings, and episode notes completely offline with clean TXT/JSON export.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(watchlistNotesPatch)
}

// =========================================================================
// 5. PRIVACY & SECURITY SHIELDS (2)
// =========================================================================

@Suppress("unused")
val netflixBiometricPinLockPatch = patch(
    name = "Fail-Closed Biometric & PIN App Lock",
    description = "Secures Netflix profiles and watch history behind fail-closed Android BiometricPrompt and PIN authentication.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(netflixAppLockPatch)
}

@Suppress("unused")
val netflixZeroTelemetryCleanSharePatch = patch(
    name = "Zero-Telemetry, Hide Device IDs & Clean Share Links",
    description = "Blocks Netflix telemetry beacons, masks device/carrier identifiers, VPN flags & Bluetooth scan results, and strips trkid/shareUuid/vlang trackers from shared links.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        blockTelemetryPatch,
        hideDeviceIdentifiersPatch,
        sanitizeShareLinksPatch,
    )
}
