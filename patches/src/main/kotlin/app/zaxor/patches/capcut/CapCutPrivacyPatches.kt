/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.capcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private val trackingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

// Measurement and install-attribution entry points only. Messaging, sign-in and ad providers stay enabled.
private val collectorComponents = setOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.appsflyer.SingleInstallBroadcastReceiver",
)

private val collectionFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
)

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

internal fun optOutOfTracking(doc: Document) {
    val app = doc.elements("application").firstOrNull()
        ?: throw PatchException("CapCut: application element missing")
    doc.elements("uses-permission")
        .filter { it.getAttribute("android:name") in trackingPermissions }
        .forEach { it.parentNode.removeChild(it) }
    for (tag in listOf("service", "receiver")) {
        doc.elements(tag)
            .filter { it.getAttribute("android:name") in collectorComponents }
            .forEach { it.setAttribute("android:enabled", "false") }
    }
    val present = doc.elements("meta-data").filter { it.parentNode === app }
        .associateBy { it.getAttribute("android:name") }
    for ((name, value) in collectionFlags) {
        val node = present[name] ?: doc.createElement("meta-data").also {
            it.setAttribute("android:name", name)
            app.appendChild(it)
        }
        node.setAttribute("android:value", value)
    }
}

private val trackerManifest = resourcePatch {
    execute { document("AndroidManifest.xml").use { optOutOfTracking(it) } }
}

@Suppress("unused")
val capCutTrackerOptOut = bytecodePatch(
    name = "CapCut Block Telemetry",
    description = "Opt out of Google and Firebase measurement, remove advertising ID permissions, and drop AppLog custom events. Other diagnostics may still be sent.",
    default = false,
) {
    compatibleWith(capCut)
    category("03 · Privacy")
    dependsOn(trackerManifest)
    execute {
        val log = "Lcom/bytedance/applog/AppLogInstance;"
        for (payload in listOf(emptyArray(), arrayOf("Landroid/os/Bundle;"), arrayOf("Lorg/json/JSONObject;"))) {
            Target(log, "onEventV3", "V", "Ljava/lang/String;", *payload).returnNothing()
        }
    }
}

@Suppress("unused")
val capCutRemoveAds = bytecodePatch(
    name = "CapCut Remove Ads",
    description = "Report splash and configured ad placements as disabled. Rewards that require watching an ad are not granted.",
    default = false,
) {
    compatibleWith(capCut)
    category("04 · Interface")
    execute {
        Target("Lcom/vega/adapi/config/BaseAdConfigData;", "i", "Z").returnFalse()
        Target("Lcom/vega/adapi/config/SplashAdConfigData;", "i", "Z").returnFalse()
        Target("Lcom/vega/business/ad/impl/AdServiceImpl;", "h", "Z", "Z", "Z").returnFalse()
    }
}

private object ColdStartPrompt : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("ColdStartLoginHelper")),
)

@Suppress("unused")
val capCutRemoveLoginPrompts = bytecodePatch(
    name = "CapCut Remove Login Prompts",
    description = "Hide the sign-in prompts shown at startup and around export. Online features still need an account.",
    default = false,
) {
    compatibleWith(capCut)
    category("04 · Interface")
    execute {
        // The startup helper is renamed on every build, so it is located by its log tag.
        val cold = ColdStartPrompt.matchAll(2..2).map { it.method }
        if (cold.map { it.definingClass }.distinct().size != 1) throw PatchException("CapCut: ambiguous startup login helper")
        cold.forEach { it.addInstructions(0, "const/4 v0, 0x0\nreturn v0") }
        val export = "Lcom/vega/export/loginreward/ExportLoginRewardManager;"
        Target(export, "b", "Z").returnFalse()
        Target(export, "d", "Z").returnFalse()
    }
}

@Suppress("unused")
val capCutBlockLogin = bytecodePatch(
    name = "CapCut Block Login Screens",
    description = "Cancel every request to open the sign-in screen. You cannot sign in while this is applied.",
    default = false,
) {
    compatibleWith(capCut)
    category("04 · Interface")
    execute {
        Target(
            "Lcom/lemon/LoginUtilKt;", "doLogin", "V",
            "Landroid/app/Activity;", "Landroid/os/Bundle;", "Z", "Lkotlin/jvm/functions/Function1;",
        ).prepend(
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface { p3, v0 }, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
        )
    }
}

@Suppress("unused")
val capCutForcedUpdate = bytecodePatch(
    name = "CapCut Disable Forced Update",
    description = "Stop the server-controlled update popup from appearing.",
    default = false,
) {
    compatibleWith(capCut)
    category("04 · Interface")
    execute { Target("Lcom/vega/main/update/VersionUpdateService;", "a", "Z").returnFalse() }
}

internal fun keptLanguages(option: String): Set<String> =
    setOf("en") + option.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }

internal fun isDroppableLocale(fileName: String, keep: Set<String>): Boolean =
    fileName.endsWith(".json") &&
        fileName.removeSuffix(".json").lowercase().substringBefore('-').substringBefore('_') !in keep

@Suppress("unused")
val capCutLocaleSlimmer = resourcePatch(
    name = "CapCut Locale Slimmer",
    description = "Remove in-app translation files for languages you do not keep. English is always kept.",
    default = false,
) {
    compatibleWith(capCut)
    category("02 · Packaging")
    val languages by stringOption(
        key = "capcutLanguages",
        default = "en,vi",
        title = "Languages to keep",
        description = "Comma-separated language codes, for example en,vi,pt.",
        required = true,
    )
    execute {
        val keep = keptLanguages(languages!!)
        val files: List<File> = get("assets/locales").listFiles().orEmpty().toList()
        if (files.isEmpty()) throw PatchException("CapCut: translation assets not found")
        files.filter { isDroppableLocale(it.name, keep) }.forEach { delete("assets/locales/${it.name}") }
    }
}
