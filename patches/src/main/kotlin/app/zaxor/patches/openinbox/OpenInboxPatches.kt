// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.openinbox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

private val target = Compatibility(
    name = "OpenInbox",
    packageName = "io.openinbox.mobile",
    description = "OpenInbox disposable temporary email client",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x0F172A,
    formFactor = FormFactor.MOBILE,
    signatures = setOf("4419383c796f8d438ac092995f98b2338cba5b55cb43c7eee494181b43f59368"),
    targets = listOf(
        AppTarget(
            version = "1.2.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 26),
            minSdk = 24,
        ),
    ),
)

private val bannerRequestAd = Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsBannerAdViewManager;",
    name = "requestAd",
    returnType = "V",
)

private val interstitialLoad = Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsInterstitialModule;",
    name = "interstitialLoad",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;"),
)

private val interstitialShow = Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsInterstitialModule;",
    name = "interstitialShow",
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

private val appOpenLoad = Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsAppOpenModule;",
    name = "appOpenLoad",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;"),
)

private val appOpenShow = Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsAppOpenModule;",
    name = "appOpenShow",
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

private val entitlementInfosMap = Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;"),
)

private val pairIpInitialize = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private val pairIpLocalCheck = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    parameters = emptyList(),
)

private val pairIpIsLocalPassed = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private val pairIpErrorDialog = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = emptyList(),
)

private val pairIpShutdown = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private val rnAnalyticsLogEvent = Fingerprint(
    definingClass = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

private val rnAnalyticsSetEnabled = Fingerprint(
    definingClass = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
)

private val crashlyticsIsEnabled = Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "isCrashlyticsCollectionEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

private val crashlyticsSendUnsent = Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "sendUnsentReports",
    returnType = "V",
    parameters = emptyList(),
)

private val crashlyticsRecordException = Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "recordException",
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

private val crashlyticsSetEnabledBool = Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

val openInboxRemoveAds = patch(
    name = "OpenInbox Remove Ads",
    description = "Blocks Google Mobile Ads banner, interstitial, and app-open ads while preserving server-verified rewarded ads.",
    default = true,
) {
    compatibleWith(target)
    category("OpenInbox · Ads")
    execute {
        bannerRequestAd.method.addInstructions(0, "return-void")
        interstitialLoad.method.addInstructions(0, "return-void")
        appOpenLoad.method.addInstructions(0, "return-void")

        val resolveAndReturn = """
            const/4 p1, 0x0
            invoke-interface {p4, p1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
            return-void
        """.trimIndent()
        interstitialShow.method.addInstructions(0, resolveAndReturn)
        appOpenShow.method.addInstructions(0, resolveAndReturn)
    }
}

val openInboxClientPremiumUnlock = patch(
    name = "OpenInbox Client Premium Unlock",
    description = "Injects active client-side RevenueCat entitlement entries (premium/pro) to unlock local UI gates; server-enforced backend limits remain server-validated.",
    default = false,
) {
    compatibleWith(target)
    category("OpenInbox · Premium")
    execute {
        val method = entitlementInfosMap.method
        val returnIndex = method.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIndex < 0) error("EntitlementInfosMapperKt.map return-object not found")

        // At return-object v6, v0..v5 are scratch registers and v6 holds the result Map ("all", "active").
        method.addInstructions(
            returnIndex,
            """
            new-instance v0, Ljava/util/HashMap;
            invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

            const-string v1, "identifier"
            const-string v2, "premium"
            invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "isActive"
            sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-interface {v0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "willRenew"
            invoke-interface {v0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "isSandbox"
            sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-interface {v0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "periodType"
            const-string v4, "NORMAL"
            invoke-interface {v0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "store"
            const-string v4, "PLAY_STORE"
            invoke-interface {v0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "productIdentifier"
            const-string v4, "premium_monthly"
            invoke-interface {v0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v3, "pro"

            const-string v1, "all"
            invoke-interface {v6, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v4
            instance-of v5, v4, Ljava/util/Map;
            if-eqz v5, :skip_all
            check-cast v4, Ljava/util/Map;
            invoke-interface {v4, v2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            invoke-interface {v4, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            :skip_all

            const-string v1, "active"
            invoke-interface {v6, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v4
            instance-of v5, v4, Ljava/util/Map;
            if-eqz v5, :skip_active
            check-cast v4, Ljava/util/Map;
            invoke-interface {v4, v2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            invoke-interface {v4, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            :skip_active
            """.trimIndent(),
        )
    }
}

val openInboxBypassPlayLicenseCheck = patch(
    name = "OpenInbox Bypass Play License Check",
    description = "Disables PairIP Play Store installer and license verification dialogs for patched sideloaded builds.",
    default = true,
) {
    compatibleWith(target)
    category("OpenInbox · Compatibility")
    execute {
        pairIpInitialize.method.addInstructions(0, "return-void")
        pairIpErrorDialog.method.addInstructions(0, "return-void")
        pairIpShutdown.method.addInstructions(0, "return-void")
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """.trimIndent()
        pairIpLocalCheck.method.addInstructions(0, returnTrue)
        pairIpIsLocalPassed.method.addInstructions(0, returnTrue)
    }
}

val openInboxDisableTelemetry = patch(
    name = "OpenInbox Disable Analytics & Crashlytics",
    description = "Disables Firebase Analytics event logging and Crashlytics crash reporting.",
    default = true,
) {
    compatibleWith(target)
    category("OpenInbox · Privacy")
    execute {
        rnAnalyticsLogEvent.method.addInstructions(
            0,
            """
            const/4 p1, 0x0
            invoke-interface {p3, p1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
            return-void
            """.trimIndent(),
        )
        rnAnalyticsSetEnabled.method.addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
        crashlyticsIsEnabled.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return v0
            """.trimIndent(),
        )
        crashlyticsSendUnsent.method.addInstructions(0, "return-void")
        crashlyticsRecordException.method.addInstructions(0, "return-void")
        crashlyticsSetEnabledBool.method.addInstructions(0, "const/4 p1, 0x0")
    }
}

val openInboxClonePackage = patch(
    name = "OpenInbox Clone Package",
    description = "Renames the package to io.openinbox.mobile.x0r so the patched build can coexist with stock OpenInbox.",
    default = false,
) {
    compatibleWith(target)
    category("OpenInbox · Compatibility")
    execute {
        document("AndroidManifest.xml").use { isolateOpenInboxProfile(it.documentElement) }
    }
}

private val adTrackingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

val openInboxStripAdTrackingPermissions = patch(
    name = "OpenInbox Strip Ad Tracking Permissions",
    description = "Removes AD_ID and AdServices attribution/topics permissions from AndroidManifest.xml.",
    default = true,
) {
    compatibleWith(target)
    category("OpenInbox · Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = (0 until nodes.length)
                .map { nodes.item(it) as Element }
                .filter { it.getAttribute("android:name") in adTrackingPermissions }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

val openInboxCustomAppName = patch(
    name = "OpenInbox Custom App Name",
    description = "Changes the launcher app label in AndroidManifest.xml.",
    default = false,
) {
    compatibleWith(target)
    category("OpenInbox · Appearance")
    val appNameOption = stringOption(
        key = "appName",
        default = "OpenInbox X0R",
        title = "App name",
        description = "Custom launcher label for OpenInbox.",
    )
    execute {
        val label = appNameOption.value?.trim().orEmpty().ifEmpty { "OpenInbox X0R" }
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                (apps.item(0) as Element).setAttribute("android:label", label)
            }
        }
    }
}
