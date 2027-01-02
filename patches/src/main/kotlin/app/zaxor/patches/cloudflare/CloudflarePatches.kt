// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.cloudflare

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private val target = Compatibility(
    name = "1.1.1.1",
    packageName = "com.cloudflare.onedotonedotonedotone",
    description = "1.1.1.1 + WARP: Safer Internet",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xF38020,
    formFactor = FormFactor.MOBILE,
    signatures = setOf("9740dbe3d7f20a4c47c50219ecf6051cb33d4e7fb7d5c35f58177bc3478e053c"),
    targets = listOf(
        AppTarget(
            version = "6.38.12",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 5722),
            minSdk = 24,
        ),
    ),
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

private val crashlyticsDidCrash = Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "didCrashOnPreviousExecution",
    returnType = "Z",
    parameters = emptyList(),
)

private val analyticsSetCurrentScreen = Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

val cloudflareDisableTelemetry = patch(
    name = "1.1.1.1 Disable Crashlytics & Analytics",
    description = "Disables Firebase Crashlytics reporting and Firebase Analytics screen tracking while preserving WARP connectivity.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Privacy")
    execute {
        crashlyticsSendUnsent.method.addInstructions(0, "return-void")
        crashlyticsRecordException.method.addInstructions(0, "return-void")
        crashlyticsSetEnabledBool.method.addInstructions(0, "const/4 p1, 0x0")
        crashlyticsDidCrash.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return v0
            """.trimIndent(),
        )
        analyticsSetCurrentScreen.method.addInstructions(0, "return-void")
    }
}

private val adServicesPermissions = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

val cloudflareStripAdPermissions = patch(
    name = "1.1.1.1 Strip AdServices Permissions",
    description = "Removes AdServices ad-ID and attribution permissions from AndroidManifest.xml.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = (0 until nodes.length)
                .map { nodes.item(it) as Element }
                .filter { it.getAttribute("android:name") in adServicesPermissions }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

val cloudflareMultiWindow = patch(
    name = "1.1.1.1 Multi-Window Support",
    description = "Enables resizeableActivity on application and activities for split-screen and freeform windows.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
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

val cloudflareCustomAppName = patch(
    name = "1.1.1.1 Custom App Name",
    description = "Changes the launcher app label in AndroidManifest.xml.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
    val appNameOption = stringOption(
        key = "appName",
        default = "1.1.1.1 X0R",
        title = "App name",
        description = "Custom launcher label for 1.1.1.1.",
    )
    execute {
        val label = appNameOption.value?.trim().orEmpty().ifEmpty { "1.1.1.1 X0R" }
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                (apps.item(0) as Element).setAttribute("android:label", label)
            }
        }
    }
}
