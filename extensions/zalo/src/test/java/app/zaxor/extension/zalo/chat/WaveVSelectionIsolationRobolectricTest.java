/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32)
public class WaveVSelectionIsolationRobolectricTest {
    @Test public void restoredPreferencesDoNotActivateOmittedFeatures() {
        Context context = RuntimeEnvironment.getApplication();
        String[] keys = {
            ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE,
            ZaxorPrefs.WAVE_V_AUTO_SAVE_DRAFTS,
            ZaxorPrefs.WAVE_V_CLEAN_TEXT_COPY,
            ZaxorPrefs.WAVE_V_QUICK_JUMP_PINNED,
            ZaxorPrefs.WAVE_V_COMPACT_STICKER_BAR,
            ZaxorPrefs.WAVE_V_CALL_NETWORK_HUD,
            ZaxorPrefs.WAVE_V_CACHE_BREAKDOWN,
            ZaxorPrefs.WAVE_V_HIGH_CONTRAST_TIMESTAMPS,
            ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD
        };
        SharedPreferences prefs = ZaxorPrefs.of(context);
        SharedPreferences.Editor set = prefs.edit();
        for (String key : keys) set.putBoolean(key, true);
        assertTrue(set.commit());
        try {
            assertFalse(WaveVZaloSuite.isConfirmUnfriendLeaveEnabled(context));
            assertFalse(WaveVZaloSuite.isAutoSaveDraftsEnabled(context));
            assertFalse(WaveVZaloSuite.isCleanTextCopyEnabled(context));
            assertFalse(WaveVZaloSuite.isQuickJumpPinnedEnabled(context));
            assertFalse(WaveVZaloSuite.isCompactStickerBarEnabled(context));
            assertFalse(WaveVZaloSuite.isCallNetworkHudEnabled(context));
            assertFalse(WaveVZaloSuite.isCacheBreakdownEnabled(context));
            assertFalse(WaveVZaloSuite.isHighContrastTimestampsEnabled(context));
            assertFalse(WaveVZaloSuite.isMiniChatBoundsGuardEnabled(context));
        } finally {
            SharedPreferences.Editor reset = prefs.edit();
            for (String key : keys) reset.remove(key);
            reset.apply();
        }
    }
}
