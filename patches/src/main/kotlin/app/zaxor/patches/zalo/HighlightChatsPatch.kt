/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NORMAL_MSG_MODULE_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val CONVERSATION_MODEL = "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;"

internal val highlightChatsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, conversationGlassMenuPatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIGHLIGHT_CHATS, selfReportedHook = true)

        val attach = mainApplicationAttachBaseContext()
        val startIdx = attachBaseContextSuperIndex(attach) + 1
        attach.addInstructions(startIdx, "invoke-static {}, $CHAT_ROW_HIGHLIGHTER->registerMenu()V")

        val touched = mutableListOf(attach)
        val rowCls = classDefByOrNull(NORMAL_MSG_MODULE_VIEW)
        if (rowCls != null) {
            val mutCls = mutableClassDefBy(rowCls)
            // Hook draw/dispatchDraw to paint Aurora highlight overlay cleanly.
            val drawMethod = mutCls.methods.firstOrNull {
                (it.name == "onDraw" || it.name == "dispatchDraw") &&
                    it.parameterTypes == listOf("Landroid/graphics/Canvas;") &&
                    it.returnType == "V"
            }
            if (drawMethod != null) {
                drawMethod.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p1}, $CHAT_ROW_HIGHLIGHTER->drawHighlightOverlay(Landroid/view/View;Landroid/graphics/Canvas;)V",
                )
                touched.add(drawMethod)
            }
            // Hook the bind method that accepts a Conversation-bearing item model.
            val bindMethod = mutCls.methods.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes.size >= 1 &&
                    m.implementation?.instructions?.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.returnType == CONVERSATION_MODEL
                    } == true
            }
            if (bindMethod != null) {
                bindMethod.addInstructions(
                    0,
                    "invoke-static {p0, p1}, $CHAT_ROW_HIGHLIGHTER->onBindRow(Landroid/view/View;Ljava/lang/Object;)V",
                )
                touched.add(bindMethod)
            }
        }

        registerHooks(PatchId.HIGHLIGHT_CHATS, *touched.toTypedArray())
        attachZaxorSettings("attachHighlightChats")
    }
}
