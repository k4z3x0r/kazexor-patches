// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.tinder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private val target = Compatibility(
    name = "Tinder",
    packageName = "com.tinder",
    description = "Tinder: Dating, Chat & Friends",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0xFE3C72,
    formFactor = FormFactor.MOBILE,
    signatures = setOf("8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b"),
    targets = listOf(
        AppTarget(
            version = "17.48.2",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 17480231),
            minSdk = 32,
        ),
    ),
)

private val analyticsSetCurrentScreen = Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

private val fbAdViewLoad = Fingerprint(
    definingClass = "Lcom/facebook/ads/AdView;",
    name = "loadAd",
    returnType = "V",
    parameters = emptyList(),
)

private val fbAdViewLoadConfig = Fingerprint(
    definingClass = "Lcom/facebook/ads/AdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lcom/facebook/ads/AdView\$AdViewLoadConfig;"),
)

private val fbInterstitialLoad = Fingerprint(
    definingClass = "Lcom/facebook/ads/InterstitialAd;",
    name = "loadAd",
    returnType = "V",
    parameters = emptyList(),
)

private val fbInterstitialLoadConfig = Fingerprint(
    definingClass = "Lcom/facebook/ads/InterstitialAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lcom/facebook/ads/InterstitialAd\$InterstitialLoadAdConfig;"),
)

private val fbInterstitialShow = Fingerprint(
    definingClass = "Lcom/facebook/ads/InterstitialAd;",
    name = "show",
    returnType = "Z",
    parameters = emptyList(),
)

val tinderRemoveAds = patch(
    name = "Tinder Remove Audience Network Ads",
    description = "Blocks Facebook Audience Network AdView and InterstitialAd loading and display.",
    default = true,
) {
    compatibleWith(target)
    category("Tinder · Ads")
    execute {
        fbAdViewLoad.method.addInstructions(0, "return-void")
        fbAdViewLoadConfig.method.addInstructions(0, "return-void")
        fbInterstitialLoad.method.addInstructions(0, "return-void")
        fbInterstitialLoadConfig.method.addInstructions(0, "return-void")
        fbInterstitialShow.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return v0
            """.trimIndent(),
        )
    }
}

val tinderDisableTracking = patch(
    name = "Tinder Disable AppsFlyer & Firebase Screen Tracking",
    description = "Disables AppsFlyer event/location/session reporting and Firebase screen tracking.",
    default = true,
) {
    compatibleWith(target)
    category("Tinder · Privacy")
    execute {
        analyticsSetCurrentScreen.method.addInstructions(0, "return-void")
        val implTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.superclass == "Lcom/appsflyer/AppsFlyerLib;") {
                implTypes += classDef.type
            }
        }
        val voidHooks = setOf("start", "logEvent", "logLocation", "logSession", "logAdRevenue")
        for (type in implTypes) {
            val mutable = mutableClassDefByOrNull(type) ?: continue
            for (m in mutable.methods) {
                if (m.name in voidHooks && m.returnType == "V" && m.implementation != null) {
                    m.addInstructions(0, "return-void")
                }
            }
        }
    }
}

private val tinderPrivacyPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.DETECT_SCREEN_CAPTURE",
    "android.permission.DETECT_SCREEN_RECORDING",
)

val tinderStripPrivacyPermissions = patch(
    name = "Tinder Strip Ad ID & Screen-Capture Detection Permissions",
    description = "Removes AD_ID, DETECT_SCREEN_CAPTURE, and DETECT_SCREEN_RECORDING permissions from AndroidManifest.xml.",
    default = true,
) {
    compatibleWith(target)
    category("Tinder · Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = (0 until nodes.length)
                .map { nodes.item(it) as Element }
                .filter { it.getAttribute("android:name") in tinderPrivacyPermissions }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

val tinderMultiWindow = patch(
    name = "Tinder Multi-Window Support",
    description = "Enables resizeableActivity on application and activities for split-screen and freeform windows.",
    default = true,
) {
    compatibleWith(target)
    category("Tinder · Appearance")
    execute {
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            for (i in 0 until apps.length) {
                (apps.item(i) as? Element)?.setAttribute("android:resizeableActivity", "true")
            }
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                (activities.item(i) as? Element)?.setAttribute("android:resizeableActivity", "true")
            }
        }
    }
}

val tinderCustomAppName = patch(
    name = "Tinder Custom App Name",
    description = "Changes the launcher app label in AndroidManifest.xml.",
    default = false,
) {
    compatibleWith(target)
    category("Tinder · Appearance")
    val appNameOption = stringOption(
        key = "appName",
        default = "Tinder X0R",
        title = "App name",
        description = "Custom launcher label for Tinder.",
    )
    execute {
        val label = appNameOption.value?.trim().orEmpty().ifEmpty { "Tinder X0R" }
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                (apps.item(0) as Element).setAttribute("android:label", label)
            }
        }
    }
}
