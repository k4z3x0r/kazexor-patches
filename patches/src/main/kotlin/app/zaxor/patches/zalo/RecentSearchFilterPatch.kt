/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val RECENT_FILTER = "Lapp/zaxor/extension/zalo/messages/RecentSearchFilter;"
private const val PROFILE = "Lcom/zing/zalo/control/ContactProfile;"
private const val LIST_TYPE = "Ljava/util/List;"

private object RecentSearchMerge : Fingerprint(
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("features@globalsearch@globalsearch_v3@recent_search@contact_shown"),
        string("), OAs ("),
        string("Load searched history: Contacts ("),
    ),
)

// One shared dependency so either selection works independently of the contacts grid.
internal val recentSearchFilterPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    extendWith(ZALO_EXTENSION_FILE)
    execute {
        check(RecentSearchMerge.matchAll(1..1).size == 1)
        val method = RecentSearchMerge.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val merge = code.indices.single { i ->
            val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
            code[i].opcode == Opcode.INVOKE_STATIC && ref?.returnType == "Ljava/util/ArrayList;" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/Collection;", "Ljava/lang/Iterable;")
        }
        val call = code[merge] as FiveRegisterInstruction
        fun source(index: Int, destination: Int, cast: String): Int {
            val move = code[index] as TwoRegisterInstruction
            val conversion = code[index + 1]
            check(move.opcode == Opcode.MOVE_OBJECT && move.registerA == destination)
            check(conversion.opcode == Opcode.CHECK_CAST && (conversion as OneRegisterInstruction).registerA == destination)
            check((conversion as ReferenceInstruction).reference.toString() == cast)
            return move.registerB
        }
        val contacts = source(merge - 4, call.registerC, "Ljava/util/Collection;")
        val accounts = source(merge - 2, call.registerD, "Ljava/lang/Iterable;")
        check(contacts != accounts)
        val cast = code[merge - 5]
        check(cast.opcode == Opcode.CHECK_CAST && (cast as OneRegisterInstruction).registerA == accounts &&
            (cast as ReferenceInstruction).reference.toString() == LIST_TYPE)
        check(code.drop(merge).any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
                ref.parameterTypes.map { t -> t.toString() } == listOf(LIST_TYPE, LIST_TYPE) &&
                (it as FiveRegisterInstruction).registerE == accounts
        })
        val ctor = classDefBy(PROFILE).methods.single {
            it.name == "<init>" && it.parameterTypes.map { t -> t.toString() } == listOf("Lorg/json/JSONObject;")
        }
        val body = checkNotNull(ctor.implementation).instructions.toList()
        val uid = body.indices.mapNotNull { i ->
            if (((body[i] as? ReferenceInstruction)?.reference as? StringReference)?.string != "uid") return@mapNotNull null
            val getter = (body.getOrNull(i + 1) as? ReferenceInstruction)?.reference as? MethodReference
            val result = body.getOrNull(i + 2) as? OneRegisterInstruction ?: return@mapNotNull null
            val store = body.getOrNull(i + 3) as? TwoRegisterInstruction ?: return@mapNotNull null
            if (getter?.definingClass != "Lorg/json/JSONObject;" || getter.name != "optString" ||
                result.opcode != Opcode.MOVE_RESULT_OBJECT || store.opcode != Opcode.IPUT_OBJECT ||
                store.registerA != result.registerA) return@mapNotNull null
            ((store as ReferenceInstruction).reference as FieldReference).takeIf {
                it.definingClass == PROFILE && it.type == "Ljava/lang/String;"
            }?.name
        }.single()
        bakeStringStub(RECENT_FILTER, "profileUidField", uid)
        // Only replace the two in-memory inputs, after coroutine resumption and before sorting.
        method.addInstructions(merge - 4, """
            invoke-static/range {v$contacts .. v$contacts}, $RECENT_FILTER->contacts($LIST_TYPE)$LIST_TYPE
            move-result-object v$contacts
            invoke-static/range {v$accounts .. v$accounts}, $RECENT_FILTER->accounts($LIST_TYPE)$LIST_TYPE
            move-result-object v$accounts
        """.trimIndent())
    }
}
