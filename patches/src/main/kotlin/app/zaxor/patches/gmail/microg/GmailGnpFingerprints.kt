// patches/src/main/kotlin/app/zaxor/patches/gmail/microg/GmailGnpFingerprints.kt

package app.zaxor.patches.gmail.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private fun gnpHeaderFilters() = listOf(
    methodCall(smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"),
    opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    methodCall(
        parameters = listOf("L", "Ljava/lang/String;"),
        returnType = "V",
        location = MatchAfterWithin(3),
    ),
    methodCall(
        parameters = listOf("L", "Ljava/lang/String;"),
        returnType = "V",
        location = MatchAfterWithin(5),
    ),
)

/** GNP API-key registration builds both Android identity headers in this method. */
internal object GmailGnpRegistrationHeadersFingerprint : Fingerprint(
    filters = gnpHeaderFilters(),
    strings = listOf("One of Account Name, Zwieback or API Key must be set."),
)

private object GmailGnpRequestHeadersClassFingerprint : Fingerprint(
    strings = listOf("One of Account representation or API Key must be set."),
)

/** Other GNP API-key requests also need the original package and signing certificate. */
internal object GmailGnpRequestHeadersFingerprint : Fingerprint(
    classFingerprint = GmailGnpRequestHeadersClassFingerprint,
    filters = gnpHeaderFilters(),
)
