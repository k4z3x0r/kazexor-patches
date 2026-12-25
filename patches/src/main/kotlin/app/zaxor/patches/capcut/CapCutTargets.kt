/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.capcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

/** A method with a stable, unobfuscated owner in the audited CapCut build. */
internal class Target(owner: String, name: String, returnType: String, vararg parameters: String) : Fingerprint(
    definingClass = owner,
    name = name,
    returnType = returnType,
    parameters = parameters.toList(),
)

internal fun Fingerprint.prepend(smali: String) {
    matchAll(1..1)
    method.addInstructions(0, smali)
}

internal fun Fingerprint.returnFalse() = prepend("const/4 v0, 0x0\nreturn v0")

internal fun Fingerprint.returnNothing() = prepend("return-void")
