// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object TinderConstants {
    const val PACKAGE_TINDER = "com.tinder"
    const val EXTENSION_FILE = "extensions/tinder.mpe"
    const val AUTO_SWIPE_HOOKS = "Lapp/zaxor/extension/tinder/TinderAutoSwipeHooks;"
    const val AUTO_UNMATCH_HOOKS = "Lapp/zaxor/extension/tinder/TinderAutoUnmatchHooks;"
    const val CONTROL_HUB_CLASS = "Lapp/zaxor/extension/tinder/TinderControlHub;"

    const val CATEGORY_ADS = "Tinder · Ads"
    const val CATEGORY_PAYWALL = "Tinder · Paywalls & Upsells"
    const val CATEGORY_UNLOCKS = "Tinder · Unlocks & Features"
    const val CATEGORY_PRIVACY = "Tinder · Privacy"
    const val CATEGORY_APPEARANCE = "Tinder · Appearance"

    val COMPATIBILITY_TINDER = Compatibility(
        name = "Tinder",
        packageName = PACKAGE_TINDER,
        description = "Tinder: Dating, Chat & Friends",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFE3C72,
        formFactor = FormFactor.MOBILE,
        signatures = setOf("8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b"),
        targets = listOf(
            AppTarget(
                version = "17.48.2",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 17480231),
                minSdk = 32,
            ),
        ),
    )

    /**
     * Returns the instruction index right after `super.onCreate(Bundle)` / `K0(Bundle)` / `N0(Bundle)`
     * in an Activity's `onCreate(Bundle)` so `finish()` + `return-void` never raises `SuperNotCalledException`.
     */
    fun superOnCreateInsertIndex(method: MutableMethod): Int {
        val instructions = method.implementation?.instructions ?: return 0
        val superIdx = instructions.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
            (ref.name == "onCreate" || ref.name == "K0" || ref.name == "N0") &&
                ref.parameterTypes == listOf("Landroid/os/Bundle;") &&
                ref.returnType == "V"
        }
        return if (superIdx >= 0) superIdx + 1 else 0
    }

    /**
     * Returns the instruction index right after `super.onCreate` / `super.onViewCreated` in a Fragment/DialogFragment.
     */
    fun superFragmentLifecycleInsertIndex(method: MutableMethod): Int {
        val instructions = method.implementation?.instructions ?: return 0
        val superIdx = instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.name == "onCreate" || it.name == "onViewCreated"
                } == true
        }
        return if (superIdx >= 0) superIdx + 1 else 0
    }

    /**
     * Verifies parameter register `p{paramIndex}` is not clobbered before `RETURN_VOID`.
     */
    fun isParamIntact(method: MutableMethod, paramIndex: Int): Boolean {
        val impl = method.implementation ?: return false
        val totalRegs = impl.registerCount
        val paramRegs = method.parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 } +
            if (method.accessFlags and 0x8 == 0) 1 else 0
        val targetReg = totalRegs - paramRegs + paramIndex
        return impl.instructions.none { insn ->
            insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == targetReg
        }
    }

    fun returnVoidIndices(method: MutableMethod): List<Int> {
        val insns = method.implementation?.instructions ?: return emptyList()
        return insns.mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }.reversed()
    }
}
