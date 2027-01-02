// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.shared.TinderConstants
import org.w3c.dom.Element

private val activeStateCanRewind = Fingerprint(
    definingClass = "Lch6;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
)

private val emptyStateCanRewind = Fingerprint(
    definingClass = "Leh6;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
)

private val avatarViewBind = Fingerprint(
    definingClass = "Lcom/tinder/common/view/AvatarView;",
    name = "a",
    returnType = "V",
    parameters = listOf(
        "Lcom/tinder/common/view/AvatarView;",
        "Ljava/lang/String;",
        "Z",
        "Ljava/lang/Integer;",
        "Lno3;",
        "I",
        "Loo3;",
        "I",
    ),
)

private val profileDistanceFormat = Fingerprint(
    definingClass = "Lrjw;",
    name = "r",
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "I",
        "Lcom/tinder/library/profileuiwidget/model/Profile\$Source;",
        "Z",
        "Lhyc;",
    ),
)

private val likeButtonInit = Fingerprint(
    definingClass = "Lcom/tinder/gamepad/view/LikeButton;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

private val releaseTinderAppCreate = Fingerprint(
    definingClass = "Lcom/tinder/application/ReleaseTinderApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

private val requestHeaderAdd = Fingerprint(
    definingClass = "Lhxh;",
    name = "y",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

val tinderUnlimitedRewind = patch(
    name = "Tinder Unlimited Rewind",
    description = "Forces canRewind state to true in both active and empty card-stack states.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        val guardRewind = """
            invoke-static {}, ${TinderConstants.CONTROL_HUB_CLASS}->isUnlimitedRewind()Z
            move-result v0
            if-eqz v0, :skip_rewind
            const/4 v0, 0x1
            return v0
            :skip_rewind
            nop
        """.trimIndent()
        activeStateCanRewind.method.addInstructions(0, guardRewind)
        emptyStateCanRewind.method.addInstructions(0, guardRewind)
    }
}

val tinderUnblurLikesYouPreview = patch(
    name = "Tinder Unblur Likes You Preview",
    description = "Forces AvatarView blur flag to false so Likes You / FastMatch preview avatars render unblurred.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        avatarViewBind.method.addInstructions(
            0,
            """
            invoke-static {}, ${TinderConstants.CONTROL_HUB_CLASS}->isUnblurLikes()Z
            move-result v0
            if-eqz v0, :keep_blur
            const/4 p2, 0x0
            :keep_blur
            nop
            """.trimIndent(),
        )
    }
}

val tinderModConfig = patch(
    name = "Tinder Mod Config",
    description = "Writes KazeXor Tinder Mod configuration metadata into AndroidManifest.xml.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    val debugLogging = booleanOption(
        key = "debugLogging",
        default = false,
        title = "Enable mod debug metadata",
        description = "Marks KazeXor mod debug flag in application meta-data.",
    )
    execute {
        val enabled = debugLogging.value ?: false
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val meta = doc.createElement("meta-data")
                meta.setAttribute("android:name", "com.kazexor.tinder.MOD_CONFIG")
                meta.setAttribute("android:value", if (enabled) "debug" else "release")
                appEl.appendChild(meta)
            }
        }
    }
}

val tinderAlwaysShowDistance = patch(
    name = "Tinder Always Show Distance",
    description = "Forces profile distance formatting to always render even when hide-distance flag is set.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        profileDistanceFormat.method.addInstructions(
            0,
            """
            invoke-static {}, ${TinderConstants.CONTROL_HUB_CLASS}->isAlwaysDistance()Z
            move-result v0
            if-eqz v0, :keep_dist
            const/4 p3, 0x0
            :keep_dist
            nop
            """.trimIndent(),
        )
    }
}

val tinderAutoSwipe = patch(
    name = "Tinder Auto Swipe",
    description = "Long-press the Like button to toggle turbo auto-swiping with micro-jitter.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    extendWith(TinderConstants.EXTENSION_FILE)
    val intervalMsOption = intOption(
        key = "intervalMs",
        default = 150,
        title = "Base auto-swipe interval (ms)",
        description = "Base delay between automatic likes in milliseconds (80-10000); micro-jitter is added automatically.",
    )
    execute {
        val intervalMs = (intervalMsOption.value ?: 150).coerceIn(80, 10000)
        val m = likeButtonInit.method
        if (TinderConstants.isParamIntact(m, 0)) {
            for (idx in TinderConstants.returnVoidIndices(m)) {
                m.addInstructions(
                    idx,
                    """
                    const/16 v0, $intervalMs
                    invoke-static {v0}, ${TinderConstants.AUTO_SWIPE_HOOKS}->setIntervalMs(I)V
                    invoke-static {p0}, ${TinderConstants.AUTO_SWIPE_HOOKS}->attachLikeButton(Landroid/view/View;)V
                    """.trimIndent(),
                )
            }
        }
    }
}

val tinderControlHub = patch(
    name = "Tinder Control Hub",
    description = "Installs the in-app Aurora v7.0 Control Hub (floating X0R pill and Settings entry) for Tinder.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        val m = releaseTinderAppCreate.method
        if (TinderConstants.isParamIntact(m, 0)) {
            for (idx in TinderConstants.returnVoidIndices(m)) {
                m.addInstructions(
                    idx,
                    "invoke-static {p0}, ${TinderConstants.CONTROL_HUB_CLASS}->install(Landroid/app/Application;)V",
                )
            }
        }
    }
}

val tinderAutoUnmatch = patch(
    name = "Tinder Auto Unmatch Non-Repliers",
    description = "Captures session headers to scan and unmatch stale threads where your last message received no reply.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_UNLOCKS)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        requestHeaderAdd.method.addInstructions(
            0,
            "invoke-static {p1, p2}, ${TinderConstants.AUTO_UNMATCH_HOOKS}->captureHeader(Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}
