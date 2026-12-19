package io.kazexor

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

val compactWidget = patch(
    name = "Allow a narrower home screen widget",
    description = "Lower both Locket widget resize limits from 110 dp to 48 dp. The initial size stays at 2 × 2 cells. Available sizes depend on your launcher.",
    default = false
) {
    compatibleWith(Compatibility(
        packageName = "com.locket.Locket",
        name = "Locket",
        description = "A home screen photo widget",
        signatures = setOf("f7dd2c755cbbdf342b216c453e76e2ffcb34d688e5f91499bec0341648cbcb16"),
        targets = listOf(AppTarget("2.6.0", mapOf(SupportedAbi.ARM64_V8A to 684), isExperimental = true, minSdk = 29))
    ))
    execute {
        document("res/xml/locket_widget_info.xml").use { lowerResizeFloor(it.documentElement) }
    }
}

internal fun lowerResizeFloor(provider: Element) {
    require(provider.tagName == "appwidget-provider") { "Expected Locket widget metadata" }
    fun attr(key: String) = provider.getAttribute("android:$key")
    require(attr("targetCellWidth") == "2" && attr("targetCellHeight") == "2" &&
        attr("resizeMode").split('|').toSet() == setOf("horizontal", "vertical")) {
        "Unexpected widget grid or resize policy"
    }
    val bounds = listOf("minResizeWidth", "minResizeHeight")
    for (key in bounds + listOf("minWidth", "minHeight")) {
        require(Regex("110(?:[.]0+)?(?:dip|dp)").matches(attr(key))) { "Unexpected Locket $key" }
    }
    for (key in bounds) provider.getAttributeNode("android:$key").value = "48dp"
}
