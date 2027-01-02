// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.shared.TinderConstants

private val rewardedVideoBottomSheetShow = Fingerprint(
    definingClass = "Lv6o;",
    name = "n",
    returnType = "V",
    parameters = listOf("Lcom/tinder/rewardedvideomodal/model/RewardedVideoModalType\$Rewind;"),
)

private val swipeableInterstitialAdMeasure = Fingerprint(
    definingClass = "Lcom/tinder/recsads/view/SwipeableInterstitialAdContainer;",
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
)

private val nimbusAdSuccess = Fingerprint(
    definingClass = "Lcom/tinder/adsnimbus/a;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lyo;"),
)

private val nimbusAdError = Fingerprint(
    definingClass = "Lcom/tinder/adsnimbus/a;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lcom/adsbynimbus/NimbusError;"),
)

private val liveRampEnvelope = Fingerprint(
    definingClass = "Lcom/tinder/adsliveramp/sdk/a;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ln450;", "Ljava/lang/String;"),
)

private val messageAdMatchProfileCreate = Fingerprint(
    definingClass = "Lcom/tinder/messageads/activity/MessageAdMatchProfileActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val messageAdProfileCreate = Fingerprint(
    definingClass = "Lcom/tinder/messageads/profile/MessageAdProfileActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

val tinderDisableRewardedVideoModal = patch(
    name = "Tinder Disable Watch-an-Ad & Rewarded-Video Modal",
    description = "Blocks the RewardedVideoBottomSheet / Watch-an-Ad sheet from opening on Rewind.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_ADS)
    execute {
        rewardedVideoBottomSheetShow.method.addInstructions(0, "return-void")
    }
}

val tinderDisableSwipeableInterstitialAds = patch(
    name = "Tinder Disable Swipeable Interstitial Ads",
    description = "Collapses swipe-stack interstitial ad containers to zero dimensions.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_ADS)
    execute {
        swipeableInterstitialAdMeasure.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            invoke-virtual {p0, v0, v0}, Landroid/view/View;->setMeasuredDimension(II)V
            return-void
            """.trimIndent(),
        )
    }
}

val tinderBlockNimbusAndLiveRampAds = patch(
    name = "Tinder Block Nimbus & LiveRamp Ads",
    description = "Short-circuits Nimbus ad callbacks and LiveRamp envelope ad reporting.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_ADS)
    execute {
        nimbusAdSuccess.method.addInstructions(0, "return-void")
        nimbusAdError.method.addInstructions(0, "return-void")
        liveRampEnvelope.method.addInstructions(0, "return-void")
    }
}

val tinderDisableMessageAds = patch(
    name = "Tinder Disable Message Ads",
    description = "Immediately closes MessageAdMatchProfileActivity and MessageAdProfileActivity.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_ADS)
    execute {
        val finishSmali = """
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
        """.trimIndent()
        messageAdMatchProfileCreate.method.let { m ->
            m.addInstructions(TinderConstants.superOnCreateInsertIndex(m), finishSmali)
        }
        messageAdProfileCreate.method.let { m ->
            m.addInstructions(TinderConstants.superOnCreateInsertIndex(m), finishSmali)
        }
    }
}
