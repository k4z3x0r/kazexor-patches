// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosL10nBoundaryTest.java
// Java / JUnit 4 / Regression test for boundary whitespace in app exact localization

package app.zaxor.extension.photos;

import org.junit.Test;

import app.zaxor.aurora.AuroraMultiLangDictionary;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PhotosL10nBoundaryTest {

    @Test
    public void exportQueueWarningKeepsLeadingNewline() {
        String label = "Local index only. Check the online backup before deleting anything.";
        String core = AuroraMultiLangDictionary.translate("zh-cn", label);
        assertTrue("Expected the Photos exact pack to contain the export-queue warning: " + core,
                core.contains("仅本地索引"));
        assertEquals("\n" + core, AuroraMultiLangDictionary.translate("zh-cn", "\n" + label));
    }
}
