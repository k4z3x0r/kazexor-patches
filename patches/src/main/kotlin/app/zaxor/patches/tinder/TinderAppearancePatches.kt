// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.shared.TinderConstants
import org.w3c.dom.Element

private val cameraRollSuggestedItemsInit = Fingerprint(
    definingClass = "Lcom/tinder/profileelements/ui/widget/CameraRollScanSuggestedItemsView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

private val cameraRollSuggestedItemsBind = Fingerprint(
    definingClass = "Lcom/tinder/profileelements/ui/widget/CameraRollScanSuggestedItemsView;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Z", "Z"),
)

private val amoledPureBlackColors = setOf(
    "background",
    "ds_rebrand1_color_background_bottom_sheet_default",
    "ds_rebrand1_color_background_card_sparks",
    "ds_rebrand1_color_background_gamepad_secondary_default",
    "ds_rebrand1_color_action_primary_inverse",
)

private val amoledElevatedColors = setOf(
    "ds_rebrand1_color_background_card_default",
    "ds_rebrand1_color_background_elevated",
    "ds_rebrand1_color_background_badge_notification_inactive",
    "ds_rebrand1_color_background_button_elevated",
    "ds_rebrand1_color_background_datepicker_selected",
    "ds_rebrand1_color_background_gamepad_sparks_boost_default",
    "ds_rebrand1_color_background_gamepad_sparks_like_default",
    "ds_rebrand1_color_background_gamepad_sparks_nope_default",
    "ds_rebrand1_color_background_gamepad_sparks_rewind_default",
    "ds_rebrand1_color_background_gamepad_sparks_super_like_default",
)

val tinderAmoledTheme = patch(
    name = "Tinder AMOLED Theme",
    description = "Replaces dark grey night-mode surfaces with pure black (#000000) and elevated #0A0A0A.",
    default = false,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_APPEARANCE)
    execute {
        document("res/values-night/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("name")) {
                    in amoledPureBlackColors -> el.textContent = "#000000"
                    in amoledElevatedColors -> el.textContent = "#0a0a0a"
                }
            }
        }
    }
}

val tinderGlassUi = patch(
    name = "Tinder Glass UI",
    description = "Applies translucent glassmorphic surface colors to night-mode sheets, cards, and elevated containers.",
    default = false,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_APPEARANCE)
    execute {
        document("res/values-night/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("name")) {
                    "ds_rebrand1_color_background_bottom_sheet_default" -> el.textContent = "#cc0a0a0a"
                    in amoledElevatedColors -> el.textContent = "#b3141414"
                }
            }
        }
    }
}

val tinderHideAiFeatures = patch(
    name = "Tinder Hide AI Features",
    description = "Hides AI camera-roll scan suggested items and suppresses binding.",
    default = false,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_APPEARANCE)
    execute {
        val initM = cameraRollSuggestedItemsInit.method
        if (TinderConstants.isParamIntact(initM, 0)) {
            for (idx in TinderConstants.returnVoidIndices(initM)) {
                initM.addInstructions(
                    idx,
                    """
                    const/16 v0, 0x8
                    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                    """.trimIndent(),
                )
            }
        }
        cameraRollSuggestedItemsBind.method.addInstructions(0, "return-void")
    }
}
