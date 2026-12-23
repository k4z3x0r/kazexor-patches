/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

// Only compiled in the explicit dev preview, outside the release catalog.
private val previewTarget = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    apkFileType = ApkFileType.APKM,
    targets = listOf(AppTarget(version = "26.12.01", minSdk = 32, isExperimental = true)),
)

@Suppress("unused")
val bubbleCallPreview = patch(
    name = "Confirm Calls in Floating Chats",
    description = "Confirm outgoing calls inside the originating chat window. Closing the window cancels the prompt.",
    default = true,
) {
    compatibleWith(previewTarget)
    dependsOn(confirmBeforeCallPatch)
}

@Suppress("unused")
val chatRimPreview = patch(
    name = "Sculpted Glass Chat Controls",
    description = "Add a gradient rim to glass chat controls. Includes the navigation glass and chat text color dependencies.",
    default = true,
) {
    compatibleWith(previewTarget)
    dependsOn(chatScreenGlassPatch)
}
