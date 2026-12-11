package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class VideoCallBeautyFilterTest {

    private static final String STOCK_OES_RECT =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "void main() {\n"
        + "  gl_FragColor = texture2D(oes_tex, interp_tc);\n"
        + "}\n";

    private static final String STOCK_BLUR_OES_CORNER =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "varying vec2 real_coord;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "uniform float exposureValue;\n"
        + "uniform float viewWidth;\n"
        + "uniform float viewHeight;\n"
        + "uniform float cornerRadius;\n"
        + "bool isOutsideCorners() { return false; }\n"
        + "void main() { gl_FragColor = texture2D(oes_tex, interp_tc); }\n";

    private static final String STOCK_BLUR_OES_CIRCLE =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "varying vec2 real_coord;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "uniform float exposureValue;\n"
        + "void main() { float r2 = 0.1; if (r2 > 0.25) gl_FragColor = vec4(0.0); else gl_FragColor = texture2D(oes_tex, interp_tc); }\n";

    private static final String STOCK_BLACK_CORNER =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES oes_tex;\n"
        + "void main() { gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0); }\n";

    private static final String STOCK_REMOTE_YUV =
        "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform sampler2D y_tex;\n"
        + "uniform sampler2D u_tex;\n"
        + "uniform sampler2D v_tex;\n"
        + "void main() { gl_FragColor = vec4(1.0); }\n";

    private static final String STOCK_ZRGB =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES oesTex;\n"
        + "void main() { gl_FragColor = texture2D(oesTex, interp_tc); }\n";

    private static final String STOCK_YUV_CONVERTER_OES =
        "#extension GL_OES_EGL_image_external : require\n"
        + "precision mediump float;\n"
        + "varying vec2 interp_tc;\n"
        + "uniform samplerExternalOES tex;\n"
        + "uniform vec2 xUnit;\n"
        + "uniform vec4 coeffs;\n"
        + "void main() { gl_FragColor = vec4(1.0); }\n";

    @Test
    public void rewritesAllLocalCameraOesShadersWhilePreservingUniformsAndMasks() {
        String rect = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_OES_RECT);
        assertNotEquals(STOCK_OES_RECT, rect);
        assertTrue(rect.startsWith("#extension GL_OES_EGL_image_external : require\n"));
        assertTrue(rect.contains("uniform samplerExternalOES oes_tex;"));
        assertTrue(rect.contains("uniform vec4 uKxBeautyA;"));
        assertTrue(rect.contains("uniform vec4 uKxBeautyB;"));
        assertTrue(rect.contains("kxApplyStudioBeauty(oes_tex, interp_tc, src.rgb, 0.0)"));
        assertFalse("Regular OES shader must not add unused exposureValue", rect.contains("exposureValue"));
        // Idempotent when called twice
        assertEquals(rect, VideoCallBeautyFilter.rewriteFragmentShader(rect));

        String corner = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_BLUR_OES_CORNER);
        assertTrue(corner.contains("uniform float exposureValue;"));
        assertTrue(corner.contains("uniform float viewWidth;"));
        assertTrue(corner.contains("uniform float viewHeight;"));
        assertTrue(corner.contains("uniform float cornerRadius;"));
        assertTrue(corner.contains("isOutsideCorners()"));
        assertTrue(corner.contains("kxApplyStudioBeauty(oes_tex, interp_tc, src.rgb, 1.0)"));

        String circle = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_BLUR_OES_CIRCLE);
        assertTrue(circle.contains("varying vec2 real_coord;"));
        assertTrue(circle.contains("uniform float exposureValue;"));
        assertTrue(circle.contains("dot(d, d) > 0.25"));

        String zrgb = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_ZRGB);
        assertTrue(zrgb.contains("uniform samplerExternalOES oesTex;"));
        assertTrue(zrgb.contains("kxApplyStudioBeauty(oesTex, interp_tc, src.rgb, 0.0)"));

        String yuvConv = VideoCallBeautyFilter.rewriteFragmentShader(STOCK_YUV_CONVERTER_OES);
        assertTrue(yuvConv.contains("uniform samplerExternalOES tex;"));
        assertTrue(yuvConv.contains("uniform vec2 xUnit;"));
        assertTrue(yuvConv.contains("uniform vec4 coeffs;"));
        assertTrue(yuvConv.contains("kxSampleBeauty("));
    }

    @Test
    public void leavesRemoteYuvAndBlackShadersCompletelyUntouched() {
        assertEquals(STOCK_REMOTE_YUV, VideoCallBeautyFilter.rewriteFragmentShader(STOCK_REMOTE_YUV));
        assertEquals(STOCK_BLACK_CORNER, VideoCallBeautyFilter.rewriteFragmentShader(STOCK_BLACK_CORNER));
        assertEquals("", VideoCallBeautyFilter.rewriteFragmentShader(""));
        assertEquals(null, VideoCallBeautyFilter.rewriteFragmentShader(null));
    }

    @Test
    public void presetsWarmthNormalizationAndBackupAllowlistAreConsistent() {
        VideoCallBeautyFilter.Config def = VideoCallBeautyFilter.Config.defaults();
        assertFalse("Auto studio beauty defaults cleanly to opt-in OFF", def.enabled);
        assertTrue("Upgrading Zalo's native ugly beauty shader defaults ON", def.upgradeNative);
        assertEquals(VideoCallBeautyFilter.PRESET_NATURAL_SILK, def.matchingPreset());

        for (int i = 0; i < VideoCallBeautyFilter.PRESETS.length; i++) {
            VideoCallBeautyFilter.Config p = VideoCallBeautyFilter.Config.forPreset(true, true, i);
            assertEquals(i, p.matchingPreset());
            assertTrue(p.smoothNorm() >= 0f && p.smoothNorm() <= 1f);
            assertTrue(p.brightNorm() >= 0f && p.brightNorm() <= 1f);
            assertTrue(p.rosyNorm() >= 0f && p.rosyNorm() <= 1f);
            assertTrue(p.warmthSigned() >= -1f && p.warmthSigned() <= 1f);
            assertTrue(p.clarityNorm() >= 0f && p.clarityNorm() <= 1f);
            assertFalse(VideoCallBeautyFilter.presetName(i, true).isEmpty());
            assertFalse(VideoCallBeautyFilter.presetName(i, false).isEmpty());
        }

        VideoCallBeautyFilter.Config neutral = new VideoCallBeautyFilter.Config(true, true, 50, 20, 15, 50, 30);
        assertEquals(0f, neutral.warmthSigned(), 1e-6f);
        assertEquals(-1, neutral.matchingPreset());

        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_ENABLED));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_UPGRADE_NATIVE));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_SMOOTH));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_BRIGHT));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_ROSY));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_WARMTH));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIDEO_BEAUTY_CLARITY));
    }
}
