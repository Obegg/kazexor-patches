/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Shapes seen on Zalo 26.12.02.r1 that the earlier matchers skipped without an error. */
class SilentAnchorTest {
    private val host = "Lcom/zing/zalo/comm/chathead/minichat/ui/container/HostFrameLayout;"

    private fun toggle(vararg code: ImmutableInstruction) = ImmutableMethod(
        "Lx;", "K", listOf(ImmutableMethodParameter("Z", null, null)), "V", 1, null, null,
        ImmutableMethodImplementation(4, code.toList(), null, null),
    )

    @Test fun visibilityToggleAcceptsAViewTypedCallOnlyAfterAHostCast() {
        val hide = ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0,
            ImmutableMethodReference("Landroid/view/View;", "setVisibility", listOf("I"), "V"))
        assertTrue(isOverlayVisibilityToggle(toggle(ImmutableInstruction21c(Opcode.CHECK_CAST, 0, ImmutableTypeReference(host)), hide)))
        assertFalse(isOverlayVisibilityToggle(toggle(hide)))
    }
}
