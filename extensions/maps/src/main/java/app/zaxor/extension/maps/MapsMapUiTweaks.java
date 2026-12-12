/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Clean-room runtime helpers for Google Maps X0R typography, display density (DPI),
 * and survey/feedback hygiene controls.
 */
public final class MapsMapUiTweaks {
    private static final Map<Activity, float[]> BASE_METRICS =
            Collections.synchronizedMap(new WeakHashMap<Activity, float[]>());

    private MapsMapUiTweaks() {}

    /**
     * Applies user-configured custom font scale and/or DPI density to an Activity's Resources
     * and cleanly restores its captured baseline when reset to Auto or Master Paused.
     */
    @SuppressWarnings("deprecation")
    public static void applyToActivity(Activity activity) {
        if (activity == null) return;
        if (!ZaxorMapsPrefs.fontScalePatched() && !ZaxorMapsPrefs.customDensityPatched()) return;
        try {
            Resources res = activity.getResources();
            if (res == null) return;
            Configuration cfg = res.getConfiguration();
            DisplayMetrics dm = res.getDisplayMetrics();
            if (cfg == null || dm == null) return;

            float[] base = BASE_METRICS.get(activity);
            if (base == null) {
                base = new float[] { cfg.fontScale, cfg.densityDpi, dm.density, dm.scaledDensity };
                BASE_METRICS.put(activity, base);
            }

            float targetFont = effectiveFontScale();
            float desiredFont = targetFont > 0f ? targetFont : base[0];
            int baseDpi = Math.round(base[1]);
            int targetDpi = effectiveDensityDpi(baseDpi);
            int desiredDpi = targetDpi > 0 ? targetDpi : baseDpi;

            boolean changed = Math.abs(cfg.fontScale - desiredFont) > 0.005f
                    || (desiredDpi > 0 && cfg.densityDpi != desiredDpi);
            if (!changed) return;

            Configuration next = new Configuration(cfg);
            next.fontScale = desiredFont;
            if (desiredDpi > 0) {
                next.densityDpi = desiredDpi;
                dm.densityDpi = desiredDpi;
                dm.density = desiredDpi / 160f;
            }
            dm.scaledDensity = dm.density * desiredFont;
            res.updateConfiguration(next, dm);
        } catch (Throwable ignored) {}
    }

    /** Clamps custom UI font scale percentage (0 = Auto/System, or 75..160; UI presets offer 85..145). */
    public static int clampFontScalePct(int pct) {
        if (pct <= 0) return 0;
        if (pct < 75) return 75;
        if (pct > 160) return 160;
        return pct;
    }

    /** Returns custom fontScale float (> 0) or 0f when Auto / paused / unpatched. */
    public static float effectiveFontScale() {
        if (!ZaxorMapsPrefs.fontScalePatched() || ZaxorMapsPrefs.isMasterPaused()) return 0f;
        int pct = clampFontScalePct(ZaxorMapsPrefs.FONT_SCALE_PCT);
        if (pct <= 0) return 0f;
        ZaxorMapsPrefs.recordHit("font_scale.applied");
        return pct / 100f;
    }

    /** Clamps custom UI display density scale percentage (0 = Auto, or 80..125). */
    public static int clampDensityScalePct(int pct) {
        if (pct <= 0) return 0;
        if (pct < 80) return 80;
        if (pct > 125) return 125;
        return pct;
    }

    /** Pure-Java DPI scaling helper (returns scaled densityDpi clamped to 120..800, or 0 for Auto/100%). */
    public static int scaleDensityDpi(int baseDpi, int rawPct) {
        if (baseDpi <= 0) return 0;
        int pct = clampDensityScalePct(rawPct);
        if (pct <= 0 || pct == 100) return 0;
        int scaled = Math.round(baseDpi * (pct / 100f));
        if (scaled < 120) scaled = 120;
        if (scaled > 800) scaled = 800;
        return scaled;
    }

    /** Computes scaled Configuration.densityDpi (> 0) or 0 when Auto / paused / unpatched. */
    public static int effectiveDensityDpi(int baseDpi) {
        if (baseDpi <= 0 || !ZaxorMapsPrefs.customDensityPatched() || ZaxorMapsPrefs.isMasterPaused()) return 0;
        int scaled = scaleDensityDpi(baseDpi, ZaxorMapsPrefs.DENSITY_SCALE_PCT);
        if (scaled <= 0) return 0;
        ZaxorMapsPrefs.recordHit("display_density.applied");
        return scaled;
    }

    public static boolean shouldDisableSurveys() {
        if (!ZaxorMapsPrefs.disableSurveysPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.DISABLE_SURVEYS) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("surveys.disabled");
        return true;
    }

    public static boolean shouldDisableShakeFeedback() {
        if (!ZaxorMapsPrefs.disableSurveysPatched() || ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.DISABLE_SURVEYS) {
            return false;
        }
        ZaxorMapsPrefs.recordHit("shake_feedback.disabled");
        return true;
    }

    public static boolean filterShakeFeedbackEnabled(boolean stockEnabled) {
        if (shouldDisableShakeFeedback()) return false;
        return stockEnabled;
    }
}
