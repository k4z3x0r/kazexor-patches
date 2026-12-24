/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val ANDROID = "http://schemas.android.com/apk/res/android"

internal fun scalePhotoSelectionCount(root: Element) {
    fun Element.attr(name: String) = getAttributeNS(ANDROID, name)
    val all = root.getElementsByTagName("*")
    val elements = (0 until all.length).map { all.item(it) as Element }
    fun byId(id: String) = elements.singleOrNull { it.attr("id") in setOf("@id/$id", "@+id/$id") }
    val controls = byId("bottom_controls")
    val count = byId("selected_photo_count_text")
    val send = byId("send_layout")
    require(root.tagName == "RelativeLayout" && controls?.tagName == "FrameLayout" &&
        controls.parentNode === root && controls.attr("layout_alignParentBottom") == "true" &&
        send?.tagName == "FrameLayout" && send.parentNode === root && send.attr("clickable") == "true" &&
        count?.tagName == "com.zing.zalo.ui.widget.RobotoTextView" && count.parentNode === controls &&
        count.attr("layout_height") == "wrap_content" && count.attr("layout_width") == "wrap_content" &&
        count.attr("textSize") == "@dimen/f0" && !count.hasAttributeNS(ANDROID, "text")) {
        "Photo selection count layout changed or is ambiguous"
    }
    checkNotNull(count).setAttributeNS(ANDROID, "android:textSize", "14sp")
}

@Suppress("unused")
val readablePhotoSelectionCountPatch = patch(
    name = "Readable Photo Selection Count",
    description = "Experimental. Makes the live selected-photo count follow the Android font size. Select when patching.",
    default = false,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    execute {
        document("res/layout/media_picker_view.xml").use { xml -> scalePhotoSelectionCount(xml.documentElement) }
    }
}
