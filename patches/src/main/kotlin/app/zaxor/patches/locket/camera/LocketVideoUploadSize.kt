/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.SupportedAbi
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CAMERA
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import app.zaxor.patches.locket.shared.LocketConstants.PACKAGE_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FILE = "Ljava/io/File;"
private const val URI = "Landroid/net/Uri;"
private const val MP4 = "video/mp4"
private val videoUpload = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("upload_video", "Video destination must be persisted before upload", MP4),
)

@Suppress("unused")
val locketVideoUploadSizePatch = bytecodePatch(
    name = "Locket Video Upload Size",
    description = "Show the local video size in bytes before a new upload.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(version = "2.6.2", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 688), minSdk = 32)),
    ))
    category(CATEGORY_CAMERA)
    dependsOn(locketAuroraHubPatch)
    execute {
        val upload = videoUpload.method
        val (index, file) = localVideoUriCall(upload.implementation?.instructions?.toList().orEmpty())
            ?: throw PatchException("Expected one final MP4 file URI before native upload")
        upload.replaceInstruction(index, "invoke-static {v$file}, $HOOKS_CLASS->videoUploadUri($FILE)$URI")
        markLocketFeatureApplied(LocketFeatureId.VIDEO_UPLOAD_SIZE)
    }
}

/** Require the file URI to flow directly into the MP4 enqueue call in the same basic block. */
internal fun localVideoUriCall(code: List<Instruction>): Pair<Int, Int>? {
    return code.mapIndexedNotNull { i, insn ->
        val call = insn as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
        val target = insn.ref() as? MethodReference ?: return@mapIndexedNotNull null
        if (insn.opcode != Opcode.INVOKE_STATIC || call.registerCount != 1 || target.definingClass != URI ||
            target.name != "fromFile" || target.parameterTypes != listOf(FILE) || target.returnType != URI
        ) return@mapIndexedNotNull null
        val uri = code.getOrNull(i + 1) as? OneRegisterInstruction ?: return@mapIndexedNotNull null
        if (uri.opcode != Opcode.MOVE_RESULT_OBJECT) return@mapIndexedNotNull null
        var mp4 = false
        for (next in code.drop(i + 2).take(24)) {
            if (next is OffsetInstruction || !next.opcode.canContinue() ||
                (next.opcode.setsRegister() && (next as? OneRegisterInstruction)?.registerA == uri.registerA)
            ) break
            if ((next.ref() as? StringReference)?.string == MP4) mp4 = true
            val invoke = next as? FiveRegisterInstruction ?: continue
            val methodRef = next.ref() as? MethodReference ?: continue
            if (mp4 && next.opcode == Opcode.INVOKE_VIRTUAL && invoke.registerCount == 3 &&
                invoke.registerD == uri.registerA && methodRef.parameterTypes.size == 2 &&
                methodRef.parameterTypes.first() == URI && methodRef.parameterTypes.last().startsWith('L') &&
                methodRef.returnType.startsWith('L')
            ) return@mapIndexedNotNull i to call.registerC
        }
        null
    }.singleOrNull()
}

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference
