// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.shared.TinderConstants

private val cmpConsentCreate = Fingerprint(
    definingClass = "Lcom/tinder/cmp/ConsentActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val cmpTcfConsentCreate = Fingerprint(
    definingClass = "Lcom/tinder/cmp/tcfupdate/TcfConsentActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val existingUserConsentCreate = Fingerprint(
    definingClass = "Lcom/tinder/feature/consent/internal/activity/ExistingUserConsentActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val typingHeartbeatInvoke = Fingerprint(
    definingClass = "Ls070;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

private val linkGenAddParam = Fingerprint(
    definingClass = "Lcom/appsflyer/share/LinkGenerator;",
    name = "addParameter",
    returnType = "Lcom/appsflyer/share/LinkGenerator;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

private val linkGenAddParams = Fingerprint(
    definingClass = "Lcom/appsflyer/share/LinkGenerator;",
    name = "addParameters",
    returnType = "Lcom/appsflyer/share/LinkGenerator;",
    parameters = listOf("Ljava/util/Map;"),
)

private val linkGenSetReferrerUid = Fingerprint(
    definingClass = "Lcom/appsflyer/share/LinkGenerator;",
    name = "setReferrerUID",
    returnType = "Lcom/appsflyer/share/LinkGenerator;",
    parameters = listOf("Ljava/lang/String;"),
)

private val linkGenSetCampaign = Fingerprint(
    definingClass = "Lcom/appsflyer/share/LinkGenerator;",
    name = "setCampaign",
    returnType = "Lcom/appsflyer/share/LinkGenerator;",
    parameters = listOf("Ljava/lang/String;"),
)

private val chatActivityCreate = Fingerprint(
    definingClass = "Lcom/tinder/feature/chat/internal/chat/activity/ChatActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val sentrySetDsn = Fingerprint(
    definingClass = "Lio/sentry/w6;",
    name = "setDsn",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

val tinderDisableConsentPrompt = patch(
    name = "Tinder Disable Consent Prompt",
    description = "Immediately closes CMP, TCF, and existing-user consent prompt activities.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PRIVACY)
    execute {
        val finishSmali = """
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
        """.trimIndent()
        listOf(cmpConsentCreate, cmpTcfConsentCreate, existingUserConsentCreate).forEach { fp ->
            val m = fp.method
            m.addInstructions(TinderConstants.superOnCreateInsertIndex(m), finishSmali)
        }
    }
}

val tinderDisableTypingIndicator = patch(
    name = "Tinder Disable Typing Indicator",
    description = "Suppresses outgoing typing indicator heartbeats by returning an empty Flowable.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PRIVACY)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        typingHeartbeatInvoke.method.addInstructions(
            0,
            """
            invoke-static {}, ${TinderConstants.CONTROL_HUB_CLASS}->isBlockTyping()Z
            move-result v0
            if-eqz v0, :allow_typing
            invoke-static {}, Lio/reactivex/Flowable;->empty()Lio/reactivex/Flowable;
            move-result-object v0
            return-object v0
            :allow_typing
            nop
            """.trimIndent(),
        )
    }
}

val tinderCleanShares = patch(
    name = "Tinder Clean Shares",
    description = "Strips AppsFlyer tracking parameters, campaign tags, and referrer UIDs from generated share links.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PRIVACY)
    extendWith(TinderConstants.EXTENSION_FILE)
    execute {
        val guardClean = """
            invoke-static {}, ${TinderConstants.CONTROL_HUB_CLASS}->isCleanShares()Z
            move-result v0
            if-eqz v0, :allow_param
            return-object p0
            :allow_param
            nop
        """.trimIndent()
        listOf(linkGenAddParam, linkGenAddParams, linkGenSetReferrerUid, linkGenSetCampaign).forEach { fp ->
            fp.method.addInstructions(0, guardClean)
        }
    }
}

val tinderChatPrivacy = patch(
    name = "Tinder Chat Privacy",
    description = "Applies FLAG_SECURE to ChatActivity so chat screens cannot be captured or screen-recorded.",
    default = false,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PRIVACY)
    execute {
        val m = chatActivityCreate.method
        m.addInstructions(
            TinderConstants.superOnCreateInsertIndex(m),
            """
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            if-eqz v0, :skip_secure
            const/16 v1, 0x2000
            invoke-virtual {v0, v1}, Landroid/view/Window;->addFlags(I)V
            :skip_secure
            nop
            """.trimIndent(),
        )
    }
}

val tinderDisableSentryTelemetry = patch(
    name = "Tinder Disable Sentry Telemetry",
    description = "Prevents Sentry from configuring a DSN so crash/breadcrumb telemetry is never uploaded.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PRIVACY)
    execute {
        sentrySetDsn.method.addInstructions(0, "return-void")
    }
}
