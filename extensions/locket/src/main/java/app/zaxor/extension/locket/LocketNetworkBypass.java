/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNetworkBypass.java
// Java / Android API 26+ / Clean-room runtime policy helpers for Gold, Anti-Delete, Screenshot, Play Integrity & SSL Pinning

package app.zaxor.extension.locket;

/**
 * Clean-room runtime policy helpers consulted by DEX hooks and in-app modules for
 * Gold entitlement, anti-delete retention, screenshot unblock, Play Integrity fallback,
 * and SSL pinning bypass.
 */
@SuppressWarnings("unused")
public final class LocketNetworkBypass {

    private static final String PLACEHOLDER_APP_CHECK_TOKEN = "kazexor-appcheck-placeholder-token";

    private LocketNetworkBypass() {
    }

    public static boolean isGoldUnlocked() {
        return isFeatureActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD);
    }

    public static boolean shouldKeepDeletedLockets() {
        return isFeatureActive(LocketPatchFeature.KEEP_DELETED_LOCKETS);
    }

    public static boolean shouldKeepUnsentMessages() {
        return isFeatureActive(LocketPatchFeature.KEEP_UNSENT_MESSAGES);
    }

    public static boolean shouldUnsendAnyMessage() {
        return isFeatureActive(LocketPatchFeature.UNSEND_ANY_MESSAGE);
    }

    public static boolean shouldUnblockScreenshot() {
        return isFeatureActive(LocketPatchFeature.SCREENSHOT_PRIVACY_UNBLOCK);
    }

    public static boolean shouldBypassPlayIntegrity() {
        return isFeatureActive(LocketPatchFeature.BYPASS_PLAY_INTEGRITY);
    }

    public static boolean shouldBypassSslPinning() {
        return isFeatureActive(LocketPatchFeature.BYPASS_SSL_PINNING);
    }

    public static String getPlaceholderAppCheckToken() {
        return PLACEHOLDER_APP_CHECK_TOKEN;
    }

    private static boolean isFeatureActive(LocketPatchFeature feature) {
        return LocketPatchesSettings.isApplied(feature) && LocketPatchesSettings.isActive(feature);
    }
}
