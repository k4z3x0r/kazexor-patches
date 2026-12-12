/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LocketNative223RegressionTest {

    @Test
    public void videoRecordingConfigUsesNestedSchemaAndConfiguredDuration() {
        LocketPatchesSettings.markApplied(LocketPatchFeature.HIGH_QUALITY_MEDIA.id);
        LocketPatchesSettings.applyPatchDefault(LocketPatchOption.HQ_MAX_RECORDING_SEC.id + "=25");

        String fallback = LocketNative223ConfigBridge.resolveOverride("android_camera_video_recording", null);
        assertEquals("{\"default\":{\"maximum_duration\":25000},\"gold\":{\"maximum_duration\":25000}}", fallback);

        String stockNested = "{\"default\":{\"maximum_duration\":2500},\"gold\":{\"maximum_duration\":10000}}";
        String patched = LocketNative223ConfigBridge.resolveOverride("android_camera_video_recording", stockNested);
        assertTrue(patched.contains("\"default\":{\"maximum_duration\":25000}"));
        assertTrue(patched.contains("\"gold\":{\"maximum_duration\":25000}"));
    }

    @Test
    public void cleanWidgetBridgeAndWidgetImageFallbackAreNullSafe() {
        LocketCleanWidget.updateAppWidget(null, 1, null);
        assertEquals(0, LocketVipWidgetEngine.resolveWidgetImageId(null, "com.locket.Locket"));
        assertEquals(0, LocketVipWidgetEngine.resolveWidgetImageId(null, ""));
    }
}
