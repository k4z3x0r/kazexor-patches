/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val MEDIA_PICKER = "Lcom/zing/zalo/ui/picker/mediapicker/MediaPickerView;"
private const val GALLERY_PICKER = "Lcom/zing/zalo/ui/picker/gallerypicker/GalleryPickerView;"
private const val MEDIA_ITEM = "Lcom/zing/zalo/data/mediapicker/model/MediaItem;"
private const val PHOTO_REVIEW = "Lapp/zaxor/extension/zalo/media/SelectedPhotoReview;"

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
    description = "Experimental. Scales the selected-photo count and opens the native preview from that count in the chat gallery.",
    default = false,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        val picker = mutableClassDefBy(MEDIA_PICKER)
        val gallery = mutableClassDefBy(GALLERY_PICKER)
        val selection = picker.methods.single { it.name == "h7" && it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/util/List;" }
        val visibleItems = picker.methods.single { it.name == "Y6" && it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/util/List;" }
        val parentLookup = picker.methods.single { it.name == "e7" && it.parameterTypes.isEmpty() &&
            it.returnType.startsWith("L") }
        val parent = (checkNotNull(parentLookup.implementation).instructions.first()
            as? ReferenceInstruction)?.reference as? MethodReference
        check(parent != null && parent.parameterTypes.isEmpty() && parent.returnType == parentLookup.returnType)
        val preview = gallery.methods.single { method ->
            method.returnType == "V" && method.parameterTypes.size == 3 &&
                method.parameterTypes.first().toString() == MEDIA_ITEM &&
                method.parameterTypes.all { it.startsWith("L") } &&
                method.implementation?.instructions?.any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == "Lcom/zing/zalo/ui/picker/landingpage/LandingPageView;" &&
                        call.name == "<init>"
                } == true
        }
        // The native preview gets both lists through the gallery's current child picker.
        val previewPicker = checkNotNull(preview.implementation).instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == GALLERY_PICKER && it.type == MEDIA_PICKER }
            .map { it.name }
            .distinct()
            .single()
        val bind = picker.methods.single { it.name == "I5" && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Landroid/os/Bundle;") }
        val code = checkNotNull(bind.implementation).instructions
        val superBind = (code.getOrNull(1) as? ReferenceInstruction)?.reference as? MethodReference
        check(superBind != null && code[1].opcode == Opcode.INVOKE_SUPER &&
            superBind.name == bind.name && superBind.returnType == bind.returnType &&
            superBind.parameterTypes.map(CharSequence::toString) == bind.parameterTypes.map(CharSequence::toString)) {
            "Native picker binding moved"
        }
        bakeStringStub(PHOTO_REVIEW, "selectionMethod", selection.name)
        bakeStringStub(PHOTO_REVIEW, "visibleItemsMethod", visibleItems.name)
        bakeStringStub(PHOTO_REVIEW, "parentMethod", parent.name)
        bakeStringStub(PHOTO_REVIEW, "activePickerField", previewPicker)
        bakeStringStub(PHOTO_REVIEW, "previewMethod", preview.name)
        preview.parameterTypes.drop(1).forEachIndexed { index, type ->
            bakeStringStub(PHOTO_REVIEW, if (index == 0) "previewAnchorType" else "previewTransitionType",
                type.toString().removePrefix("L").removeSuffix(";").replace('/', '.'))
        }
        bind.addInstructions(2, """
            invoke-static/range {p0 .. p1}, $PHOTO_REVIEW->attach(Ljava/lang/Object;Landroid/view/View;)V
        """.trimIndent())
        document("res/layout/media_picker_view.xml").use { xml -> scalePhotoSelectionCount(xml.documentElement) }
        registerApplied(PatchId.READABLE_PHOTO_SELECTION_COUNT)
        registerTouched(PatchId.READABLE_PHOTO_SELECTION_COUNT, bind)
    }
}
