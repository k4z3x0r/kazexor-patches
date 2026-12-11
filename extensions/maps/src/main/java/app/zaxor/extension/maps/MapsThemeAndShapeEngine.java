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
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

/**
 * 100% clean-room KazeXor AMOLED Black / Forced Light theme filter,
 * sharp rectangle card corner styler, and Blue Pin reticle overlay.
 */
public final class MapsThemeAndShapeEngine {

    private static final String TAG_BLUE_PIN = "zaxor_maps_blue_pin";
    public static final String MODE_SYSTEM = "system";
    public static final String MODE_AMOLED_BLACK = "amoled";
    public static final String MODE_LIGHT_MAP = "light";
    public static final String MODE_MIN_POWER_SAVING = "min_power";

    private MapsThemeAndShapeEngine() {}

    public static void apply(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()) {
            clearThemeFilter(activity);
            removeBluePin(activity);
            return;
        }
        if (ZaxorMapsPrefs.amoledThemePatched()) {
            String mode = normalizeThemeMode(ZaxorMapsPrefs.MAP_THEME_MODE);
            applyUiModeHint(activity, mode);
            applyWindowFilter(activity, mode);
        } else {
            clearThemeFilter(activity);
        }

        if (ZaxorMapsPrefs.rectangleShapesPatched() && ZaxorMapsPrefs.RECTANGLE_SHAPES) {
            applyRectangleCorners(activity.getWindow().getDecorView(), 0);
        }
        if (ZaxorMapsPrefs.bluePinPatched() && ZaxorMapsPrefs.BLUE_PIN_RETICLE) {
            attachBluePin(activity);
        } else {
            removeBluePin(activity);
        }
    }

    public static String normalizeThemeMode(String raw) {
        if (MODE_AMOLED_BLACK.equalsIgnoreCase(raw)) return MODE_AMOLED_BLACK;
        if (MODE_LIGHT_MAP.equalsIgnoreCase(raw)) return MODE_LIGHT_MAP;
        if (MODE_MIN_POWER_SAVING.equalsIgnoreCase(raw)) return MODE_MIN_POWER_SAVING;
        return MODE_SYSTEM;
    }

    private static void applyUiModeHint(Activity activity, String mode) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                UiModeManager umm = (UiModeManager) activity.getSystemService(Context.UI_MODE_SERVICE);
                if (umm != null) {
                    if (MODE_AMOLED_BLACK.equals(mode) || MODE_MIN_POWER_SAVING.equals(mode)) {
                        umm.setApplicationNightMode(UiModeManager.MODE_NIGHT_YES);
                    } else if (MODE_LIGHT_MAP.equals(mode)) {
                        umm.setApplicationNightMode(UiModeManager.MODE_NIGHT_NO);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void applyWindowFilter(Activity activity, String mode) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (MODE_MIN_POWER_SAVING.equals(mode)) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                ColorMatrix mono = new ColorMatrix();
                mono.setSaturation(0f);
                ColorMatrix dim = new ColorMatrix(new float[]{
                        0.72f, 0f, 0f, 0f, -20f,
                        0f, 0.72f, 0f, 0f, -20f,
                        0f, 0f, 0.72f, 0f, -20f,
                        0f, 0f, 0f, 1f, 0f
                });
                mono.postConcat(dim);
                Paint p = new Paint();
                p.setColorFilter(new ColorMatrixColorFilter(mono));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                ZaxorMapsPrefs.recordHit("theme.min_power");
            } else if (MODE_AMOLED_BLACK.equals(mode)) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                ColorMatrix cm = new ColorMatrix(new float[]{
                        1.06f, 0f, 0f, 0f, -14f,
                        0f, 1.06f, 0f, 0f, -14f,
                        0f, 0f, 1.06f, 0f, -14f,
                        0f, 0f, 0f, 1f, 0f
                });
                Paint p = new Paint();
                p.setColorFilter(new ColorMatrixColorFilter(cm));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                ZaxorMapsPrefs.recordHit("theme.amoled");
            } else if (MODE_LIGHT_MAP.equals(mode)) {
                int nightMask = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                if (nightMask == Configuration.UI_MODE_NIGHT_YES) {
                    ColorMatrix cm = new ColorMatrix(new float[]{
                            1.10f, 0f, 0f, 0f, 16f,
                            0f, 1.10f, 0f, 0f, 16f,
                            0f, 0f, 1.10f, 0f, 16f,
                            0f, 0f, 0f, 1f, 0f
                    });
                    Paint p = new Paint();
                    p.setColorFilter(new ColorMatrixColorFilter(cm));
                    decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                } else {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
                ZaxorMapsPrefs.recordHit("theme.light");
            } else {
                clearThemeFilter(activity);
            }
        } catch (Throwable ignored) {}
    }

    private static void clearThemeFilter(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            decor.setLayerType(View.LAYER_TYPE_NONE, null);
        } catch (Throwable ignored) {}
    }

    /**
     * Converts overly rounded card drawables into crisp 3dp rectangular surfaces.
     */
    private static void applyRectangleCorners(View view, int depth) {
        if (view == null || depth > 14) return;
        Object tag = view.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return;

        try {
            Drawable bg = view.getBackground();
            if (bg instanceof GradientDrawable) {
                ((GradientDrawable) bg).setCornerRadius(dp(view.getContext(), 3));
            }
            if (view instanceof ViewGroup && view.getClipToOutline()) {
                final float radius = dp(view.getContext(), 3);
                view.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View v, Outline outline) {
                        outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
                    }
                });
            }
        } catch (Throwable ignored) {}

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyRectangleCorners(vg.getChildAt(i), depth + 1);
            }
        }
    }

    private static void attachBluePin(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            if (root.findViewWithTag(TAG_BLUE_PIN) != null) return;

            View pin = new BluePinView(activity);
            pin.setTag(TAG_BLUE_PIN);
            int size = dp(activity, 26);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = Gravity.CENTER;
            root.addView(pin, lp);
        } catch (Throwable ignored) {}
    }

    private static void removeBluePin(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            View v = root.findViewWithTag(TAG_BLUE_PIN);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static final class BluePinView extends View {
        private final Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BluePinView(Context ctx) {
            super(ctx);
            outerPaint.setColor(0xFF1D4ED8);
            outerPaint.setStyle(Paint.Style.STROKE);
            outerPaint.setStrokeWidth(dp(ctx, 2));
            innerPaint.setColor(0xFF38BDF8);
            innerPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float r = Math.min(cx, cy) - 3f;
            canvas.drawCircle(cx, cy, r, outerPaint);
            canvas.drawCircle(cx, cy, r * 0.42f, innerPaint);
        }
    }

    private static int dp(Context ctx, int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }
}
