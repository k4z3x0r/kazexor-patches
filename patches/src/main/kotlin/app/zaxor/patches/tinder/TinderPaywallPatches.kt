// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.tinder.shared.TinderConstants

private val paywallFlowLaunch = Fingerprint(
    definingClass = "Li3p;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lw32;",
        "Lcom/tinder/purchasecommon/exception/PaywallFlowException;",
        "Lrpy;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
    ),
)

private val headlessPurchaseUpsellCreate = Fingerprint(
    definingClass = "Lcom/tinder/headlesspurchaseupsell/internal/view/HeadlessPurchaseUpsellActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val primetimeBoostUpsellCreate = Fingerprint(
    definingClass = "Lcom/tinder/primetimeboostupsell/internal/view/PrimetimeBoostUpsellActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val inAppReviewDialogSuspend = Fingerprint(
    definingClass = "Lcom/tinder/inappreview/compose/f;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

private val boostUpsellDialogViewCreated = Fingerprint(
    definingClass = "Lcz4;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private val secretAdmirerDialogCreate = Fingerprint(
    definingClass = "Lcom/tinder/feature/secretadmirer/internal/view/SecretAdmirerUpsellDialogFragment;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val platinumMatchListUpsellInit = Fingerprint(
    definingClass = "Lcom/tinder/match/views/PlatinumMatchListUpsellView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

private val matchListOfferUpsellInit = Fingerprint(
    definingClass = "Lcom/tinder/match/views/MatchListOfferUpsellView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

private val paywallBannerInit = Fingerprint(
    definingClass = "Lgmy;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val paywallBannerRebrandInit = Fingerprint(
    definingClass = "Lhmy;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val revenueSettingsPurchaseInit = Fingerprint(
    definingClass = "Lcom/tinder/feature/revenuesettingspurchase/internal/RevenueSettingsPurchaseView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

private val autoTopUpUpsellCreate = Fingerprint(
    definingClass = "Lcom/tinder/feature/autotopup/internal/view/AutoTopUpUpsellActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

val tinderDisablePaywallFlow = patch(
    name = "Tinder Disable Paywall Flow",
    description = "Short-circuits Tinder's central PaywallFlow launcher so paywall sheets do not open.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        paywallFlowLaunch.method.addInstructions(
            0,
            """
            sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object v0
            """.trimIndent(),
        )
    }
}

val tinderDisableHeadlessPurchaseUpsell = patch(
    name = "Tinder Disable Headless Purchase Upsell",
    description = "Immediately closes HeadlessPurchaseUpsellActivity when launched.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = headlessPurchaseUpsellCreate.method
        m.addInstructions(
            TinderConstants.superOnCreateInsertIndex(m),
            """
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
            """.trimIndent(),
        )
    }
}

val tinderDisablePrimetimeBoostUpsell = patch(
    name = "Tinder Disable Primetime Boost Upsell",
    description = "Immediately closes PrimetimeBoostUpsellActivity when launched.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = primetimeBoostUpsellCreate.method
        m.addInstructions(
            TinderConstants.superOnCreateInsertIndex(m),
            """
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
            """.trimIndent(),
        )
    }
}

val tinderRemoveRatePrompt = patch(
    name = "Tinder Remove Rate Prompt",
    description = "Prevents the in-app rating and feedback dialog from appearing.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        inAppReviewDialogSuspend.method.addInstructions(
            0,
            """
            sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object v0
            """.trimIndent(),
        )
    }
}

val tinderDisableBoostUpsell = patch(
    name = "Tinder Disable Boost Upsell",
    description = "Immediately dismisses the Boost upsell dialog fragment when created.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = boostUpsellDialogViewCreated.method
        m.addInstructions(
            TinderConstants.superFragmentLifecycleInsertIndex(m),
            """
            invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
            return-void
            """.trimIndent(),
        )
    }
}

val tinderDisableSecretAdmirerUpsell = patch(
    name = "Tinder Disable Secret Admirer Upsell",
    description = "Immediately dismisses the Secret Admirer upsell dialog fragment when created.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = secretAdmirerDialogCreate.method
        m.addInstructions(
            TinderConstants.superFragmentLifecycleInsertIndex(m),
            """
            invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
            return-void
            """.trimIndent(),
        )
    }
}

val tinderDisablePlatinumLikesUpsell = patch(
    name = "Tinder Disable Platinum Likes Upsell",
    description = "Hides PlatinumMatchListUpsellView in the matches list.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = platinumMatchListUpsellInit.method
        if (TinderConstants.isParamIntact(m, 0)) {
            for (idx in TinderConstants.returnVoidIndices(m)) {
                m.addInstructions(
                    idx,
                    """
                    const/16 v0, 0x8
                    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                    """.trimIndent(),
                )
            }
        }
    }
}

val tinderRemoveOfferPill = patch(
    name = "Tinder Remove Offer Pill",
    description = "Hides MatchListOfferUpsellView promotional offer pills in the matches list.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = matchListOfferUpsellInit.method
        if (TinderConstants.isParamIntact(m, 0)) {
            for (idx in TinderConstants.returnVoidIndices(m)) {
                m.addInstructions(
                    idx,
                    """
                    const/16 v0, 0x8
                    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                    """.trimIndent(),
                )
            }
        }
    }
}

val tinderRemovePlanBanners = patch(
    name = "Tinder Remove Plan Banners",
    description = "Hides subscription plan promotional banners (legacy and rebrand).",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        listOf(paywallBannerInit, paywallBannerRebrandInit).forEach { fp ->
            val m = fp.method
            if (TinderConstants.isParamIntact(m, 0)) {
                for (idx in TinderConstants.returnVoidIndices(m)) {
                    m.addInstructions(
                        idx,
                        """
                        const/16 v0, 0x8
                        invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

val tinderHidePremiumSettings = patch(
    name = "Tinder Hide Premium Settings",
    description = "Hides RevenueSettingsPurchaseView subscription upsell cards inside Settings.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = revenueSettingsPurchaseInit.method
        if (TinderConstants.isParamIntact(m, 0)) {
            for (idx in TinderConstants.returnVoidIndices(m)) {
                m.addInstructions(
                    idx,
                    """
                    const/16 v0, 0x8
                    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                    """.trimIndent(),
                )
            }
        }
    }
}

val tinderDisableAutoTopUpUpsell = patch(
    name = "Tinder Disable Auto Top-Up Upsell",
    description = "Immediately closes AutoTopUpUpsellActivity when launched.",
    default = true,
) {
    compatibleWith(TinderConstants.COMPATIBILITY_TINDER)
    category(TinderConstants.CATEGORY_PAYWALL)
    execute {
        val m = autoTopUpUpsellCreate.method
        m.addInstructions(
            TinderConstants.superOnCreateInsertIndex(m),
            """
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
            """.trimIndent(),
        )
    }
}
