/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Modular 62-patch Locket Studio & Feature catalog (133 internal modules, 0 feature loss)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.ads.removeAdsPatch
import app.zaxor.patches.locket.camera.alwaysOnTorchPatch
import app.zaxor.patches.locket.camera.alwaysShowZoomButtonPatch
import app.zaxor.patches.locket.camera.autoSaveSentMomentsPatch
import app.zaxor.patches.locket.camera.boomerangSlideshowPatch
import app.zaxor.patches.locket.camera.burstPhotoboothPatch
import app.zaxor.patches.locket.camera.cameraBrightnessBoostPatch
import app.zaxor.patches.locket.camera.cameraExposureAndFocusPatch
import app.zaxor.patches.locket.camera.cameraGesturesAndRemotePatch
import app.zaxor.patches.locket.camera.cameraGridOverlayPatch
import app.zaxor.patches.locket.camera.cameraOrientationRotationPatch
import app.zaxor.patches.locket.camera.cameraRollHomePreviewPatch
import app.zaxor.patches.locket.camera.capCameraPhotoResolutionPatch
import app.zaxor.patches.locket.camera.cinemaFilmFxPatch
import app.zaxor.patches.locket.camera.customLut3DStudioPatch
import app.zaxor.patches.locket.camera.defaultBackCameraPatch
import app.zaxor.patches.locket.camera.doodleBlurEditorPatch
import app.zaxor.patches.locket.camera.dualCameraPipPatch
import app.zaxor.patches.locket.camera.exifWatermarkAndSignaturePatch
import app.zaxor.patches.locket.camera.extraCaptionPresetsPatch
import app.zaxor.patches.locket.camera.fasterCameraShutterPatch
import app.zaxor.patches.locket.camera.fasterPhotoFallbackPatch
import app.zaxor.patches.locket.camera.fixWeatherLocationOverlaysPatch
import app.zaxor.patches.locket.camera.forceJpegUploadsPatch
import app.zaxor.patches.locket.camera.forceSilentShutterPatch
import app.zaxor.patches.locket.camera.galleryPhotoUploadPatch
import app.zaxor.patches.locket.camera.granularCaptionFiltersPatch
import app.zaxor.patches.locket.camera.halfFrameDiptychPatch
import app.zaxor.patches.locket.camera.highContrastCameraHudPatch
import app.zaxor.patches.locket.camera.highQualityMediaPatch
import app.zaxor.patches.locket.camera.interactiveZoomPickerPatch
import app.zaxor.patches.locket.camera.keepHolidayCaptionsPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.liveDynamicBadgesPatch
import app.zaxor.patches.locket.camera.localDraftsVaultPatch
import app.zaxor.patches.locket.camera.mechanicalShutterSoundPatch
import app.zaxor.patches.locket.camera.microphoneTogglePatch
import app.zaxor.patches.locket.camera.musicCaptionSpooferPatch
import app.zaxor.patches.locket.camera.nightBoostAndOpticalProPatch
import app.zaxor.patches.locket.camera.noCropGalleryFitPatch
import app.zaxor.patches.locket.camera.offlineCaptionMusicHistoryPatch
import app.zaxor.patches.locket.camera.opticalLensFxPatch
import app.zaxor.patches.locket.camera.pollStreakZodiacCaptionsPatch
import app.zaxor.patches.locket.camera.preventDoubleShutterPatch
import app.zaxor.patches.locket.camera.proCameraStudioPatch
import app.zaxor.patches.locket.camera.proColorToneStudioPatch
import app.zaxor.patches.locket.camera.quickCaptionTemplatesPatch
import app.zaxor.patches.locket.camera.retroDateStampPatch
import app.zaxor.patches.locket.camera.selfieScreenFlashPatch
import app.zaxor.patches.locket.camera.smoothCameraRenderPatch
import app.zaxor.patches.locket.camera.stickerOverlayEditorPatch
import app.zaxor.patches.locket.camera.storyCardStudioPatch
import app.zaxor.patches.locket.camera.textStatusStudioPatch
import app.zaxor.patches.locket.camera.unlimitedCaptionsPatch
import app.zaxor.patches.locket.camera.unlockOverlaysPatch
import app.zaxor.patches.locket.camera.unlockQrCodePatch
import app.zaxor.patches.locket.camera.unmirrorSelfiePatch
import app.zaxor.patches.locket.camera.videoBgmVoiceFxPatch
import app.zaxor.patches.locket.camera.videoFiltersAndStampPatch
import app.zaxor.patches.locket.camera.videoPassthroughPatch
import app.zaxor.patches.locket.camera.videoPlaybackControlPatch
import app.zaxor.patches.locket.camera.videoSpeedAndMutePatch
import app.zaxor.patches.locket.camera.vietnameseCaptionPresetsPatch
import app.zaxor.patches.locket.camera.virtualHorizonAndProHudPatch
import app.zaxor.patches.locket.camera.volumeZoomAndTimerPatch
import app.zaxor.patches.locket.camera.weatherLocationSpooferPatch
import app.zaxor.patches.locket.camera.zodiacSeasonSpooferPatch
import app.zaxor.patches.locket.camera.zoomTapStopsPatch
import app.zaxor.patches.locket.gold.celebrityStarBadgePatch
import app.zaxor.patches.locket.gold.customGoldColorPatch
import app.zaxor.patches.locket.gold.unlockLocketGoldPatch
import app.zaxor.patches.locket.history.customQuickReactionsPatch
import app.zaxor.patches.locket.history.exactTimestampsPatch
import app.zaxor.patches.locket.history.fixHistoryReactionsPatch
import app.zaxor.patches.locket.history.hideHistoryFriendCardPatch
import app.zaxor.patches.locket.history.historyCacheAndEventsPatch
import app.zaxor.patches.locket.history.iosSmoothHistoryBoostPatch
import app.zaxor.patches.locket.history.keepDeletedLocketsPatch
import app.zaxor.patches.locket.history.keepReactionAnimationsPatch
import app.zaxor.patches.locket.history.monthlyRewind247Patch
import app.zaxor.patches.locket.history.unlockCatchUpPatch
import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.misc.keepScreenAwakePatch
import app.zaxor.patches.locket.misc.locketWrappedStatsPatch
import app.zaxor.patches.locket.misc.memoriesCalendarAndFavoritesPatch
import app.zaxor.patches.locket.misc.nativeUxPolishPackPatch
import app.zaxor.patches.locket.misc.remoteConfigExplorerPatch
import app.zaxor.patches.locket.misc.scheduledLocketQueuePatch
import app.zaxor.patches.locket.misc.streakNudgeSilencerPatch
import app.zaxor.patches.locket.misc.uploadSizeDebugPatch
import app.zaxor.patches.locket.network.bypassPlayIntegrityPatch
import app.zaxor.patches.locket.network.bypassSslPinningPatch
import app.zaxor.patches.locket.network.showEmailLoginPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.accountExportAndLinkPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.chatExportPatch
import app.zaxor.patches.locket.privacy.chatGhostModePatch
import app.zaxor.patches.locket.privacy.disableTrackingPatch
import app.zaxor.patches.locket.privacy.friendNotificationMutePatch
import app.zaxor.patches.locket.privacy.ghostModePatch
import app.zaxor.patches.locket.privacy.keepUnsentMessagesPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.privacy.momentSearchAndVaultPatch
import app.zaxor.patches.locket.privacy.notificationPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.panicPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.privacyExifScrubberPatch
import app.zaxor.patches.locket.privacy.recentsPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.screenshotPrivacyUnblockPatch
import app.zaxor.patches.locket.privacy.unlockGroupsAndRollcallPatch
import app.zaxor.patches.locket.privacy.unsendAnyMessagePatch
import app.zaxor.patches.locket.privacy.unsendDeletePatch
import app.zaxor.patches.locket.privacy.usernameInFriendListsPatch
import app.zaxor.patches.locket.privacy.usernameLookupBypassPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.autoSaveVipMomentsPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.share.removeShareWatermarksPatch
import app.zaxor.patches.locket.share.saveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SETTINGS
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.ui.amoledBackdropThemePatch
import app.zaxor.patches.locket.ui.backgroundBlurPatch
import app.zaxor.patches.locket.ui.copyTextPatch
import app.zaxor.patches.locket.ui.customAppFontPatch
import app.zaxor.patches.locket.ui.defaultStartTabPatch
import app.zaxor.patches.locket.ui.disableHapticsPatch
import app.zaxor.patches.locket.ui.flashListGalleryPatch
import app.zaxor.patches.locket.ui.fullResAvatarSavePatch
import app.zaxor.patches.locket.ui.hideRollcallBannersPatch
import app.zaxor.patches.locket.ui.hideUpgradePromptsPatch
import app.zaxor.patches.locket.ui.highRefreshRatePatch
import app.zaxor.patches.locket.updates.bypassForcedUpdatesPatch
import app.zaxor.patches.locket.widget.cleanMinimalWidgetPatch
import app.zaxor.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import app.zaxor.patches.locket.widget.vipWidgetStudioPatch
import app.zaxor.patches.locket.widget.widgetBatteryThrottlePatch
import app.zaxor.patches.locket.widget.widgetControlPatch
import app.zaxor.patches.locket.widget.widgetProAndEncryptedBackupPatch

/**
 * Modular 59 composed Locket Widget Studio & Feature patches (plus 3 standalone patches:
 * App icon studio (35 icons), Custom app name, Disable Play Store auto-updates = 62 total).
 * Surfaces every flagship Locket engine & studio cleanly with 100% coverage of all 133 internal
 * modules, zero feature loss, Smart Recommended Defaults, and zero external name collisions.
 */

// =========================================================================
// 1. SETTINGS & CORE HUB (4)
// =========================================================================

@Suppress("unused")
val locketCoreHubSuitePatch = patch(
    name = "Locket X0R Core & Aurora Hub",
    description = "Firebase Release Signature Compatibility + Aurora X0R v5.1 Spatial Glass Hub (222+ languages, Dual When ON/OFF cards, 1-Tap Scenarios & Undo, Safe Mode, Live Hook Health, Crash Flight Recorder & Portable .kxprof Backup).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)
    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
    )
}

@Suppress("unused")
val locketUpdatesEmailLoginPatch = patch(
    name = "Forced-Update Skip & Email Sign-In",
    description = "Skips forced version-wall prompts on patched builds and always shows the direct Email sign-in button on login.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)
    dependsOn(
        bypassForcedUpdatesPatch,
        showEmailLoginPatch,
    )
}

@Suppress("unused")
val locketRemoteConfigInspectorPatch = patch(
    name = "Live Remote Config Flag Explorer",
    description = "Inspects and experiments with live Firebase Remote Config feature flags directly inside Locket X0R Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)
    dependsOn(remoteConfigExplorerPatch)
}

@Suppress("unused")
val locketNativeUxUploadHudPatch = patch(
    name = "Native UI Polish & Upload Size HUD",
    description = "Adds live JPEG/MP4 upload payload size HUD diagnostics and native UX polish toggles (QR tooltips, username suggestions, festive icon).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)
    dependsOn(
        nativeUxPolishPackPatch,
        uploadSizeDebugPatch,
    )
}

// =========================================================================
// 2. PRO CAMERA ENGINE, OPTICAL CONTROLS & STUDIO FX (34)
// =========================================================================

@Suppress("unused")
val locketInstantShutterEnginePatch = patch(
    name = "Instant Shutter & Snapshot Fallback",
    description = "Cuts camera shutter latency, adds fast preview snapshot fallback on slow HAL devices, and prevents accidental double-shutter captures.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        fasterCameraShutterPatch,
        fasterPhotoFallbackPatch,
        preventDoubleShutterPatch,
    )
}

@Suppress("unused")
val locketSmoothCameraResolutionPatch = patch(
    name = "Smooth Camera UI & Photo Resolution Cap",
    description = "Boosts viewfinder UI frame smoothness and lets you cap high-megapixel camera captures for fast, crisp uploads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        smoothCameraRenderPatch,
        capCameraPhotoResolutionPatch,
    )
}

@Suppress("unused")
val locketHighClarityMediaUploadPatch = patch(
    name = "High-Clarity Media & 92% JPEG Upload",
    description = "Upgrades photo resolution, 92% JPEG clarity, 1080p video capture bitrate/duration, and forces clean JPEG encoding.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        highQualityMediaPatch,
        forceJpegUploadsPatch,
    )
}

@Suppress("unused")
val locketCameraFacingUnmirrorPatch = patch(
    name = "Rear Camera Default & Unmirrored Selfie",
    description = "Optionally launches directly onto the rear lens and unmirrors front-camera selfies so text reads naturally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        defaultBackCameraPatch,
        unmirrorSelfiePatch,
    )
}

@Suppress("unused")
val locketViewfinderRotationPreviewPatch = patch(
    name = "Landscape Viewfinder & Home Gallery Preview",
    description = "Unlocks smooth landscape camera orientation rotation and shows your latest camera-roll thumbnail directly on the home viewfinder.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        cameraOrientationRotationPatch,
        cameraRollHomePreviewPatch,
    )
}

@Suppress("unused")
val locketShutterAcousticsPatch = patch(
    name = "Silent Shutter & Mechanical Shutter Sounds",
    description = "Silences forced OEM shutter sounds or plays crisp mechanical film-camera shutter audio profiles (Leica / Nikon / Polaroid).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        forceSilentShutterPatch,
        mechanicalShutterSoundPatch,
    )
}

@Suppress("unused")
val locketOpticalZoomBarPatch = patch(
    name = "Interactive 0.5x–5x Zoom Bar & Tap Stops",
    description = "Keeps the optical zoom pill always visible with hardware-clamped 0.5x–5x tap stops and a smooth interactive zoom picker.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        alwaysShowZoomButtonPatch,
        interactiveZoomPickerPatch,
        zoomTapStopsPatch,
    )
}

@Suppress("unused")
val locketProExposureNightBoostPatch = patch(
    name = "Pro Exposure EV, Focus Ring & Night Boost",
    description = "Adds live viewfinder EV exposure slider, tap focus ring HUD, low-light night boost, smooth autofocus, and optical distortion correction.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        cameraExposureAndFocusPatch,
        nightBoostAndOpticalProPatch,
    )
}

@Suppress("unused")
val locketSelfieFlashBrightnessPatch = patch(
    name = "Selfie Screen Flash & Viewfinder Brightness",
    description = "Adds a warm/cool soft-box front screen flash for low-light selfies and automatic viewfinder brightness boost.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        selfieScreenFlashPatch,
        cameraBrightnessBoostPatch,
    )
}

@Suppress("unused")
val locketTorchAndMicControlPatch = patch(
    name = "Hold-to-Torch LED & Viewfinder Mic Mute",
    description = "Enables continuous hold-to-torch LED lighting on the camera icon plus a 1-tap microphone mute toggle during video capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        alwaysOnTorchPatch,
        microphoneTogglePatch,
    )
}

@Suppress("unused")
val locketGalleryStillUploadPatch = patch(
    name = "Gallery Still-Photo Upload & Flash Swap",
    description = "Uploads existing still photos straight from your gallery with optional Flash-to-Gallery button swap and auto-shutter handoff.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(galleryPhotoUploadPatch)
}

@Suppress("unused")
val locketCameraGridHorizonHudPatch = patch(
    name = "Composition Grid, Horizon & Outdoor HUD",
    description = "Overlays Rule-of-Thirds / Golden Ratio grids, haptic virtual horizon level, sensor telemetry, and high-contrast outdoor HUD.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        cameraGridOverlayPatch,
        virtualHorizonAndProHudPatch,
        highContrastCameraHudPatch,
    )
}

@Suppress("unused")
val locketHardwareShutterTimerPatch = patch(
    name = "Volume-Key Zoom, Self-Timer & Remote Shutter",
    description = "Binds hardware volume buttons to optical zoom or capture, adds a 1–60s self-timer, Bluetooth headset remote shutter, and shake gestures.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        volumeZoomAndTimerPatch,
        cameraGesturesAndRemotePatch,
    )
}

@Suppress("unused")
val locketLiveFilmFiltersStudioPatch = patch(
    name = "Real-Time GPU Film Filters & Recipe Book",
    description = "15 real-time GPU iOS/film viewfinder filters, Fujifilm-style Film Recipe Book (8 curated looks + .kxfilm share codes), Pro-Mist glow, Leica frames, and Laplacian Best-Shot sharpness ranker.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        liveCameraFiltersPatch,
        proCameraStudioPatch,
    )
}

@Suppress("unused")
val locketProColorToneLabPatch = patch(
    name = "Live Viewfinder Pro Color Tone Lab",
    description = "Adjusts color temperature, contrast, saturation, film fade, and live LUT preview directly on the Locket camera pipeline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(proColorToneStudioPatch)
}

@Suppress("unused")
val locketCustomLut3DGradingPatch = patch(
    name = "Custom .cube 3D LUT Cinema Grading",
    description = "Imports and renders standard .cube 3D LUT cinema color grading files with adjustable intensity in real time.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(customLut3DStudioPatch)
}

@Suppress("unused")
val locketCinemaFilmHalationPatch = patch(
    name = "CineStill 800T Halation & Light Leak FX",
    description = "Applies analog CineStill 800T red halation bloom, vintage light leaks, grain, and chromatic RGB film effects.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(cinemaFilmFxPatch)
}

@Suppress("unused")
val locketOpticalLensEffectsPatch = patch(
    name = "Optical 0.5x Fisheye, Bokeh & Auto-HDR FX",
    description = "Simulates 0.5x fisheye wide-angle distortion, creamy optical lens bokeh, and balanced local Auto-HDR tone mapping.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(opticalLensFxPatch)
}

@Suppress("unused")
val locketDateStampExifSignaturePatch = patch(
    name = "Retro Film Date Stamp & EXIF Signature",
    description = "Stamps authentic quartz film dates and real EXIF lens/focal-length/ISO camera signatures onto captured moments.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        retroDateStampPatch,
        exifWatermarkAndSignaturePatch,
    )
}

@Suppress("unused")
val locketDualCameraPipStudioPatch = patch(
    name = "BeReal-Style Dual-Camera PiP Studio",
    description = "Captures simultaneous front-and-rear picture-in-picture moments with customizable corner placement, border style, scale, and lens swap.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(dualCameraPipPatch)
}

@Suppress("unused")
val locketHalfFramePhotoboothPatch = patch(
    name = "35mm Half-Frame Diptych & 4-Shot Photobooth",
    description = "Composes Olympus Pen F 35mm half-frame side-by-side diptychs and live 4-shot burst photobooth film strips.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        halfFrameDiptychPatch,
        burstPhotoboothPatch,
    )
}

@Suppress("unused")
val locketBoomerangReelsStudioPatch = patch(
    name = "Hardware H.264 Boomerang & Photo Reels",
    description = "Encodes smooth hardware H.264 boomerang loops and multi-photo kinetic slideshow reels ready to send directly to Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(boomerangSlideshowPatch)
}

@Suppress("unused")
val locketNoCropGalleryFitStudioPatch = patch(
    name = "No-Crop Gallery Blur Fit & Polaroid Frame",
    description = "Fits vertical and wide gallery photos cleanly inside square Locket frames with blurred backdrop padding or classic Polaroid borders.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(noCropGalleryFitPatch)
}

@Suppress("unused")
val locketStoryCardTextStatusPatch = patch(
    name = "9:16 Story Card & Aesthetic Text Status Studio",
    description = "Generates share-ready 9:16 Instagram/TikTok Story Cards and minimalist gradient/clock Text-Only status moments.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        storyCardStudioPatch,
        textStatusStudioPatch,
    )
}

@Suppress("unused")
val locketVideoPassthroughEnginePatch = patch(
    name = "Zero-Recrop Square Video Passthrough",
    description = "Preserves crisp square video quality without destructive double-recropping or aggressive re-compression.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(videoPassthroughPatch)
}

@Suppress("unused")
val locketVideoFiltersStampPatch = patch(
    name = "GPU Video Filters & Retro Stamp Sync",
    description = "Syncs your active GPU film filter, retro quartz date stamp, and no-crop aspect fit seamlessly onto recorded videos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(videoFiltersAndStampPatch)
}

@Suppress("unused")
val locketVideoSpeedBgmVoicePatch = patch(
    name = "Video Slow-Mo, 2x Speed, BGM & Voice FX",
    description = "Controls video export speed (slow-motion / 2x), mute audio export, fun Voice FX presets, and custom MP3/M4A background music mixing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        videoSpeedAndMutePatch,
        videoBgmVoiceFxPatch,
    )
}

@Suppress("unused")
val locketVideoAutoplaySaverPatch = patch(
    name = "Adaptive Wi-Fi Video Autoplay Control",
    description = "Configures Wi-Fi-only or tap-to-play video autoplay and start-muted playback to save mobile data and battery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(videoPlaybackControlPatch)
}

@Suppress("unused")
val locketDoodleMosaicEditorPatch = patch(
    name = "Freehand Doodle & Privacy Mosaic Editor",
    description = "Draws freehand ink annotations and pixelates sensitive faces, plates, or text with adjustable privacy mosaic blocks before sending.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(doodleBlurEditorPatch)
}

@Suppress("unused")
val locketStickerCutoutEditorPatch = patch(
    name = "Interactive Sticker & PNG Cutout Editor",
    description = "Places, drags, pinches, and rotates custom stickers and transparent PNG cutouts right on top of your Locket canvas.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(stickerOverlayEditorPatch)
}

@Suppress("unused")
val locketOfflineDraftsVaultPatch = patch(
    name = "Local Offline Camera Drafts Vault",
    description = "Saves unfinished photo/caption drafts locally with optional auto-archiving so you can polish and send them later.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(localDraftsVaultPatch)
}

@Suppress("unused")
val locketOverlaysAndCaptionLimitsPatch = patch(
    name = "24/7 Camera Overlays & Unlimited Captions",
    description = "Unlocks all camera overlays 24/7 with granular category filters, unlimited multi-line caption lengths, and quick caption templates.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        unlockOverlaysPatch,
        granularCaptionFiltersPatch,
        unlimitedCaptionsPatch,
        quickCaptionTemplatesPatch,
    )
}

@Suppress("unused")
val locketViralSeasonalCaptionPacksPatch = patch(
    name = "Vietnamese Viral & Seasonal Caption Packs",
    description = "Adds curated caption presets, keeps holiday/seasonal overlays unlocked year-round, and includes the Vietnamese viral caption pack.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        extraCaptionPresetsPatch,
        keepHolidayCaptionsPatch,
        vietnameseCaptionPresetsPatch,
    )
}

@Suppress("unused")
val locketInteractiveBadgesSpoofersPatch = patch(
    name = "Poll, Streak, Live Badges & Music/Weather Spoofer",
    description = "Adds interactive Poll/Streak/Zodiac caption cards, live battery/love-days/music photo badges, custom Now-Playing Music & 12-Zodiac spoofers, reliable Weather/Location spoofing, and offline caption/music history.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        pollStreakZodiacCaptionsPatch,
        liveDynamicBadgesPatch,
        musicCaptionSpooferPatch,
        weatherLocationSpooferPatch,
        fixWeatherLocationOverlaysPatch,
        zodiacSeasonSpooferPatch,
        offlineCaptionMusicHistoryPatch,
    )
}

// =========================================================================
// 3. STEALTH PRIVACY, CLEAN FEED, HISTORY & EXPORTS (13)
// =========================================================================

@Suppress("unused")
val locketGhostModeStealthPatch = patch(
    name = "Stealth Moment & Chat Ghost Mode",
    description = "Views friends' Locket moments and direct chats discreetly with manual mark-as-seen control.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        ghostModePatch,
        chatGhostModePatch,
    )
}

@Suppress("unused")
val locketExifPrivacyScrubberPatch = patch(
    name = "EXIF & GPS Photo Privacy Scrubber",
    description = "Automatically strips GPS coordinates and camera model EXIF metadata from outgoing moments before upload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(privacyExifScrubberPatch)
}

@Suppress("unused")
val locketBiometricPanicLockPatch = patch(
    name = "Biometric App Lock & Panic Privacy Blur",
    description = "Protects Locket & chats with fail-closed biometric/PIN lock plus instant shake-to-lock panic screen blur.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        appChatLockPatch,
        panicPrivacyShieldPatch,
    )
}

@Suppress("unused")
val locketRecentsNotifShieldPatch = patch(
    name = "Recents Thumbnail & Lockscreen Push Shield",
    description = "Blanks Locket previews in Android Recents and redacts sender/caption content on lockscreen push notifications.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        recentsPrivacyShieldPatch,
        notificationPrivacyShieldPatch,
    )
}

@Suppress("unused")
val locketFriendMuteUnsendVaultPatch = patch(
    name = "Friend Mute, Retract Sent & Secret Moment Vault",
    description = "Locally hides selected friends from feed, mutes per-friend alerts, unlocks retract/unsend on sent items, and adds offline moment search & biometric vault.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        localFriendMutePatch,
        friendNotificationMutePatch,
        unsendDeletePatch,
        momentSearchAndVaultPatch,
    )
}

@Suppress("unused")
val locketAdFreeTelemetryBlockerPatch = patch(
    name = "Ad-Free History & Zero-Telemetry Blocker",
    description = "Removes Nimbus history/feed ads and blocks AppsFlyer, Amplitude, Sentry, and Firebase analytics telemetry.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        removeAdsPatch,
        disableTrackingPatch,
    )
}

@Suppress("unused")
val locketCleanFeedBannersPatch = patch(
    name = "Hide Upsells, Rollcall & Streak Nudge Banners",
    description = "Declutters your feed by hiding Gold referral banners, Rollcall prompts, friend recommendation cards, and daily streak nudges.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        hideUpgradePromptsPatch,
        hideRollcallBannersPatch,
        hideHistoryFriendCardPatch,
        streakNudgeSilencerPatch,
    )
}

@Suppress("unused")
val locketSmoothHistoryGalleryPatch = patch(
    name = "iOS-Smooth History & 120Hz FlashList Gallery",
    description = "Unlocks fluid iOS-style history scrolling, 120Hz FlashList grid rendering, and expanded 60-month history cache & friend limits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        iosSmoothHistoryBoostPatch,
        flashListGalleryPatch,
        historyCacheAndEventsPatch,
    )
}

@Suppress("unused")
val locketTimestampsCopyAwakePatch = patch(
    name = "Exact Timestamps, Caption Copy & Keep Awake",
    description = "Replaces vague relative times with exact clock/date timestamps, enables long-press caption copy, and keeps the screen awake while browsing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        exactTimestampsPatch,
        copyTextPatch,
        keepScreenAwakePatch,
    )
}

@Suppress("unused")
val locketHistoryReactionsCustomBarPatch = patch(
    name = "History Emoji Reactions & Custom Quick-React",
    description = "Restores history emoji reactions, preserves smooth reaction particle animations, and lets you customize your pinned quick-react emoji bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        fixHistoryReactionsPatch,
        keepReactionAnimationsPatch,
        customQuickReactionsPatch,
    )
}

@Suppress("unused")
val locketCatchUpMonthlyRewindPatch = patch(
    name = "Catch Up Recap Deck & 24/7 Monthly Rewind",
    description = "Unlocks the Catch Up friend recap deck and keeps Monthly Rewind accessible 24/7 all month long.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        unlockCatchUpPatch,
        monthlyRewind247Patch,
    )
}

@Suppress("unused")
val locketWatermarkFreeDownloadsPatch = patch(
    name = "Watermark-Free Moment & Clean Share Downloads",
    description = "Downloads any photo or MP4 video moment directly in full quality without Locket share watermarks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        saveMomentsPatch,
        removeShareWatermarksPatch,
    )
}

@Suppress("unused")
val locketAutoSaveBulkExportPatch = patch(
    name = "Auto-Save Sent, VIP Friends & Batch Exporter",
    description = "Auto-saves your sent moments and incoming VIP friends' moments, plus batch gallery exporter, HD avatar viewer/saver, offline chat transcripts, and account link export.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        autoSaveSentMomentsPatch,
        autoSaveVipMomentsPatch,
        bulkSaveMomentsPatch,
        fullResAvatarSavePatch,
        chatExportPatch,
        accountExportAndLinkPatch,
    )
}

// =========================================================================
// 4. RADAR, WRAPPED, MEMORIES & HOME WIDGET PRO (5)
// =========================================================================

@Suppress("unused")
val locketGhostRadarWrappedPatch = patch(
    name = "Ghost Friends Radar & Locket Wrapped Studio",
    description = "Tracks inactive friend activity offline, builds Locket Wrapped stats & charts, and exports Polaroid 3x3 / 9:16 / 35mm Bestie Collage posters.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        ghostFriendsRadarPatch,
        locketWrappedStatsPatch,
    )
}

@Suppress("unused")
val locketMemoriesCalendarQueuePatch = patch(
    name = "Memories Calendar, Streak Guard & Send Queue",
    description = "Browse saved moments on a visual Memories calendar with favorites, daily streak guard reminders, and a scheduled Locket send queue.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        memoriesCalendarAndFavoritesPatch,
        scheduledLocketQueuePatch,
    )
}

@Suppress("unused")
val locketQrGroupsUsernamesPatch = patch(
    name = "3D QR Friend Code, Groups Chat & @Handles",
    description = "Unlocks 3D QR friend scanner, Groups chat & Rollcall, displays @handles in friend lists, and adds cached @username lookup fallback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        unlockQrCodePatch,
        unlockGroupsAndRollcallPatch,
        usernameInFriendListsPatch,
        usernameLookupBypassPatch,
    )
}

@Suppress("unused")
val locketHomeWidgetRefreshVipPatch = patch(
    name = "Home Widget Scheduler, Minimal & VIP Slideshow",
    description = "Configures 1–720m widget sync interval with battery throttle, clean frameless minimal widget mode, and VIP home slideshow frames.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        widgetControlPatch,
        widgetBatteryThrottlePatch,
        cleanMinimalWidgetPatch,
        vipWidgetStudioPatch,
    )
}

@Suppress("unused")
val locketWidgetBlurShortcutsBackupPatch = patch(
    name = "Widget Privacy Blur, Quick Tiles & .zaxor Backup",
    description = "Adds tap-to-shuffle & privacy blur on home widgets, Quick Settings tiles, launcher shortcuts, and encrypted .zaxor backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        widgetProAndEncryptedBackupPatch,
        quickSettingsTileAndShortcutsPatch,
    )
}

// =========================================================================
// 5. VISUAL THEMES, CUSTOM FONT & 120Hz APPEARANCE (3)
// =========================================================================

@Suppress("unused")
val locketGoldAmoledBackdropPatch = patch(
    name = "Gold Accent Palette, AMOLED & Backdrop Blur",
    description = "Customizes Locket Gold 8-color WCAG accents, true-black AMOLED & curated backdrops, frosted backdrop blur, and local self star badge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(
        customGoldColorPatch,
        amoledBackdropThemePatch,
        backgroundBlurPatch,
        celebrityStarBadgePatch,
    )
}

@Suppress("unused")
val locketCustomFontStudioPatch = patch(
    name = "Global Custom .ttf/.otf Font Studio",
    description = "Applies custom .ttf/.otf fonts and adjustable bold weight cleanly across Locket UI and captions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(customAppFontPatch)
}

@Suppress("unused")
val locketRefreshStartTabHapticsPatch = patch(
    name = "120Hz Refresh Lock, Start Tab & Mute Haptics",
    description = "Locks smooth 120Hz display refresh rate, sets your preferred initial startup tab, and optionally silences haptic vibrations.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(
        highRefreshRatePatch,
        defaultStartTabPatch,
        disableHapticsPatch,
    )
}

@Suppress("unused")
val locketGoldAndUnsendAnytimePatch = patch(
    name = "Unlock Locket Gold & Anytime Unsend",
    description = "Unlocks Locket Gold entitlement locally and enables Undo Send for chat messages past the 24-hour window.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(
        unlockLocketGoldPatch,
        unsendAnyMessagePatch,
    )
}

@Suppress("unused")
val locketAntiDeleteAndScreenshotPatch = patch(
    name = "Keep Deleted Lockets, Unsent Chat & Screenshot",
    description = "Preserves cached deleted Moments and unsent chat messages locally, and clears FLAG_SECURE for screenshots.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        keepDeletedLocketsPatch,
        keepUnsentMessagesPatch,
        screenshotPrivacyUnblockPatch,
    )
}

@Suppress("unused")
val locketPlayIntegrityAndSslBypassPatch = patch(
    name = "Bypass Play Integrity & SSL Pinning",
    description = "Provides App Check placeholder fallback on modified builds and optional OkHttp CertificatePinner bypass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        bypassPlayIntegrityPatch,
        bypassSslPinningPatch,
    )
}
