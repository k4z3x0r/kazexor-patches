package app.zaxor.extension.discord;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class DiscordThemeColorParserTest {
    @Test
    public void importsVendettaSpec2RawSemanticAndRgbaColors() {
        Map<String, Integer> resources = new HashMap<>();
        resources.put("brand_500", 0xFF050505);
        resources.put("background_primary_ash", 0xFF010101);
        resources.put("background_primary_dark", 0xFF020202);
        resources.put("background_primary_light", 0xFF030303);
        resources.put("background_primary_onyx", 0xFF040404);
        String json = "{\"spec\":2,\"rawColors\":{\"BRAND_500\":\"#AABBCC\"},"
                + "\"semanticColors\":{\"BACKGROUND_PRIMARY\":[\"#11223380\",\"#445566\",\"#778899\"]}}";

        DiscordThemeColorParser.Result result = DiscordThemeColorParser.parse(json, resources::get);

        assertEquals("", result.error);
        assertEquals(5, result.mapped);
        assertTrue(result.table.startsWith("v2:"));
        DiscordNativeWaveO.handleMonetBridge("off", "");
        assertEquals("on", DiscordNativeWaveO.handleMonetBridge("map", result.table));
        assertEquals(0x80112233, DiscordNativeWaveO.remapNativeThemeColor(0xFF010101));
        assertEquals(0xFFAABBCC, DiscordNativeWaveO.remapNativeThemeColor(0xFF050505));
        DiscordNativeWaveO.handleMonetBridge("off", "");
    }

    @Test
    public void importsRevengeColorsObjectAndReportsUnmatchedResources() {
        Map<String, Integer> resources = new HashMap<>();
        resources.put("brand_500", 0xFF010203);
        resources.put("text_default_ash", 0xFF111111);
        String json = "{\"colors\":{\"raw\":{\"BRAND_500\":\"#ABCDEF\"},"
                + "\"semantic\":{\"dark\":{\"TEXT_DEFAULT\":\"#123456\"},"
                + "\"midnight\":{\"MISSING_TOKEN\":\"#FFFFFF\"}}}}";

        DiscordThemeColorParser.Result result = DiscordThemeColorParser.parse(json, resources::get);

        assertEquals("", result.error);
        assertEquals(2, result.mapped);
        assertEquals(1, result.unmapped);
        assertTrue(result.table.contains("abcdefff"));
    }

    @Test
    public void rejectsConflictingMappingsForSameNativeColorAndMalformedInput() {
        Map<String, Integer> resources = new HashMap<>();
        resources.put("brand_500", 0xFF010203);
        resources.put("text_default_ash", 0xFF010203);
        String conflict = "{\"rawColors\":{\"BRAND_500\":\"#112233\"},"
                + "\"semanticColors\":{\"TEXT_DEFAULT\":[\"#445566\"]}}";

        DiscordThemeColorParser.Result conflictResult = DiscordThemeColorParser.parse(conflict, resources::get);
        DiscordThemeColorParser.Result invalidResult = DiscordThemeColorParser.parse("{not-json}", resources::get);

        assertEquals("no_matching_resources", conflictResult.error);
        assertEquals("invalid_json", invalidResult.error);
        assertFalse(conflictResult.table.length() > 0);
    }
}
