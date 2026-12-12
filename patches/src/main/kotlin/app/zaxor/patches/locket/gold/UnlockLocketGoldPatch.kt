/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/gold/UnlockLocketGoldPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Locket Gold entitlement policy

package app.zaxor.patches.locket.gold

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardBooleanReturnEarly
import com.android.tools.smali.dexlib2.AccessFlags

private val goldAccessToStringFingerprint = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("GoldAccess(resolved="),
)

private val hitFriendLimitFingerprint = Fingerprint(
    returnType = "Z",
    strings = listOf("hit_friend_limit"),
)

/**
 * Registers the `UNLOCK_LOCKET_GOLD` runtime policy in `MainApplication` so Locket treats the
 * session as Gold-entitled locally and hides paywall gates when enabled in Aurora X0R Settings.
 */
internal val unlockLocketGoldPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.UNLOCK_LOCKET_GOLD)

        // Native 2.2.3+ GoldAccess entitlement check hook (resolved structurally via GoldAccess.toString()).
        // Exclude Object.equals(Object)Z so Kotlin StateFlow<GoldAccess> equality diffing is never corrupted.
        goldAccessToStringFingerprint.methodOrNull?.let { goldToString ->
            mutableClassDefBy(goldToString.definingClass).methods
                .filter { m ->
                    m.returnType == "Z" &&
                        m.name != "equals" &&
                        m.implementation != null &&
                        (
                            (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                                m.parameterTypes.size == 1 &&
                                m.parameterTypes[0].toString() != "Ljava/lang/Object;") ||
                                (AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 2)
                            )
                }
                .forEach { it.guardBooleanReturnEarly(PatchFeatureId.UNLOCK_LOCKET_GOLD, true) }
        }

        // Native 2.2.3+ client-side friend limit check bypass.
        hitFriendLimitFingerprint.methodOrNull?.let { friendLimitMethod ->
            mutableClassDefBy(friendLimitMethod.definingClass).methods
                .firstOrNull {
                    it.name == friendLimitMethod.name &&
                        it.parameterTypes == friendLimitMethod.parameterTypes &&
                        it.returnType == "Z"
                }
                ?.guardBooleanReturnEarly(PatchFeatureId.UNLOCK_LOCKET_GOLD, false)
        }
    }
}
