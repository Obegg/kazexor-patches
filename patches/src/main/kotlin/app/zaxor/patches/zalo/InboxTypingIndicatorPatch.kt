/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val INBOX_TYPING_TRACKER = "Lapp/zaxor/extension/zalo/chat/InboxTypingTracker;"
private const val TYPING_NORMAL_MSG_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val TYPING_COMMON_ITEM_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"

private object IncomingTypingEventFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        literal(12000),
        literal(100),
    ),
)

internal val inboxTypingIndicatorPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INBOX_TYPING_INDICATOR)

        // 1. Hook incoming typing dispatcher.
        val typingMethod = IncomingTypingEventFingerprint.methodOrNull
        if (typingMethod != null) {
            typingMethod.addInstructions(
                0,
                """
                invoke-static/range {p1 .. p1}, $INBOX_TYPING_TRACKER->onIncomingTypingObject(Ljava/lang/Object;)V
                """.trimIndent(),
            )
            registerHooks(PatchId.INBOX_TYPING_INDICATOR, typingMethod)
        }

        // 2. Intercept preview setter in NormalMsgModuleView bind-row to show active typing indicator.
        val convRowType = ZaloConversationMenuAnchor.resolveConversationRowType()
        val normalMsgCls = mutableClassDefBy(TYPING_NORMAL_MSG_VIEW)
        val commonItemCls = classDefBy(TYPING_COMMON_ITEM_VIEW)
        val listItemType = commonItemCls.methods.single { it.name == "getMListItemModule" }.returnType
        val listItemCls = classDefBy(listItemType)
        val charSeqSetters = listItemCls.methods
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") }
            .map { it.name }

        val bindRow = normalMsgCls.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf(convRowType, "Z") &&
                method.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.definingClass == listItemType && ref.name in charSeqSetters
                } == true
        }
        val convRowCls = classDefBy(convRowType)
        val idGetter = convRowCls.methods.firstOrNull {
            it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
        }

        if (bindRow != null && idGetter != null) {
            val insns = bindRow.implementation!!.instructions.toList()
            val callIdx = insns.indexOfFirst { ins: Instruction ->
                if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@indexOfFirst false
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass == listItemType && ref.name in charSeqSetters
            }
            if (callIdx >= 0) {
                val invoke = insns[callIdx] as? Instruction35c
                if (invoke != null && invoke.registerD <= 15 && bindRow.implementation!!.registerCount - 3 >= 1) {
                    val previewReg = invoke.registerD
                    bindRow.addInstructions(
                        callIdx,
                        """
                        invoke-virtual {p1}, $convRowType->${idGetter.name}()Ljava/lang/String;
                        move-result-object v0
                        invoke-static {v0, v$previewReg}, $INBOX_TYPING_TRACKER->interceptPreview(Ljava/lang/String;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                        move-result-object v$previewReg
                        """.trimIndent(),
                    )
                    registerHooks(PatchId.INBOX_TYPING_INDICATOR, bindRow)
                }
            }
        }

        attachZaxorSettings("attachInboxTypingIndicator")
    }
}
