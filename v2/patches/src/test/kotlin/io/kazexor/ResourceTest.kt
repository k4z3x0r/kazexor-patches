package io.kazexor

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ResourceTest {
    private fun parse(xml: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(xml.byteInputStream()).documentElement

    private val target = """<share-target android:targetClass="com.zing.zalo.ui.TempShareViaActivity">
        <category android:name="com.zing.zalo.sharingShortcuts.category.SHARE_TARGET"/>
        <data android:mimeType="text/*"/><data android:mimeType="image/*"/>
        <data android:mimeType="video/*"/><data android:mimeType="*/*"/></share-target>"""
    private fun shortcuts(body: String) = parse("""<shortcuts xmlns:android="http://schemas.android.com/apk/res/android">
        <shortcut android:shortcutId="keep"/>$body</shortcuts>""")
    private val widget = """<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
        android:targetCellWidth="2" android:targetCellHeight="2" android:resizeMode="horizontal|vertical"
        android:minWidth="110dp" android:minHeight="110.0dip"
        android:minResizeWidth="110dp" android:minResizeHeight="110dp" android:updatePeriodMillis="0"/>"""

    @Test fun rejectsFoldedOrMissingResourceNames() {
        requireDistinctIds(11L, 12L)
        for ((a, b) in listOf(null to null, 11L to null, null to 12L, 11L to 11L)) {
            assertFailsWith<IllegalArgumentException> { requireDistinctIds(a, b) }
        }
    }

    @Test fun onlyDeletesConversationDeclaration() {
        val root = shortcuts(target)
        removeConversationTarget(root)
        assertEquals(0, root.getElementsByTagName("share-target").length)
        assertEquals(1, root.getElementsByTagName("shortcut").length)
        assertFailsWith<IllegalArgumentException> { removeConversationTarget(root) }
    }

    @Test fun rejectsChangedOrAmbiguousSharing() {
        for (body in listOf(target + target, target.replace("TempShare", "Other"),
            target.replace("SHARE_TARGET", "OTHER"), target.replace("video/*", "audio/*"), "")) {
            val root = shortcuts(body)
            val count = root.childNodes.length
            assertFailsWith<IllegalArgumentException> { removeConversationTarget(root) }
            assertEquals(count, root.childNodes.length)
        }
    }

    @Test fun preservesInitialGridAndUpdates() {
        val root = parse(widget)
        lowerResizeFloor(root)
        for (axis in listOf("Width", "Height")) {
            assertEquals("48dp", root.getAttribute("android:minResize$axis"))
            assertEquals("2", root.getAttribute("android:targetCell$axis"))
        }
        assertEquals("110dp", root.getAttribute("android:minWidth"))
        assertEquals("0", root.getAttribute("android:updatePeriodMillis"))
        assertFailsWith<IllegalArgumentException> { lowerResizeFloor(root) }
    }

    @Test fun failsBeforeChangingEitherDimension() {
        for (xml in listOf(widget.replace("110dp", "111dp"), widget.replace("horizontal|", ""),
            widget.replace("minResizeHeight", "unknown"), widget.replace("appwidget-provider", "view"))) {
            val root = parse(xml)
            val before = root.getAttribute("android:minResizeWidth")
            assertFailsWith<IllegalArgumentException> { lowerResizeFloor(root) }
            assertEquals(before, root.getAttribute("android:minResizeWidth"))
        }
    }
}
