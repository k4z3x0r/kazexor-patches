/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.capcut

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val RULES = "Lapp/zaxor/extension/capcut/NetworkRules;"
private val alternateServices = listOf("editor-api", "feed-api", "commerce-api", "passport-api")
private val alternateHost = Regex("(?<![A-Za-z0-9.-])(${alternateServices.joinToString("|")})\\.capcutapi\\.com(?![A-Za-z0-9.-])")

/** The rewritten string, or null when it names none of the four API hosts. */
internal fun alternateEndpoint(value: String): String? =
    alternateHost.replace(value) { "${it.groupValues[1]}-v2-boot.capcutapi.com" }.takeIf { it != value }

@Suppress("unused")
val capCutVpnCompatibility = bytecodePatch(
    name = "CapCut VPN and Proxy Compatibility",
    description = "Report no VPN or proxy to app features. Traffic routing is unchanged and servers still see your network address.",
    default = false,
) {
    compatibleWith(capCut)
    category("05 · Connectivity")
    execute {
        val vpn = Target("Lcom/vega/infrastructure/util/NetworkUtils;", "h", "Z")
        vpn.matchAll(1..1)
        // The neighbouring getter reports connectivity; only the VPN probe asks about a single transport.
        val probes = vpn.method.implementation?.instructions?.count {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "hasTransport"
        }
        if (probes != 1) throw PatchException("CapCut: unexpected VPN probe")
        vpn.returnFalse()
        Target("Lcom/ttnet/org/chromium/net/AndroidNetworkLibrary;", "checkIsVpnOn", "Z").returnFalse()
        Target("Lcom/bytedance/common/utility/DeviceUtils;", "isWifiProxy", "Z", "Landroid/content/Context;").returnFalse()
    }
}

@Suppress("unused")
val capCutGeoBlock = bytecodePatch(
    name = "CapCut Bypass Region Blocks",
    description = "Ignore the on-device list of features hidden by region. Content refused by the server stays unavailable.",
    default = false,
) {
    compatibleWith(capCut)
    category("05 · Connectivity")
    execute {
        for (kind in listOf("Cert", "Dock", "Entrance", "Page", "Scheme")) {
            Target("Lcom/vega/core/privacy/fbv/geoblock/GeoBlockConfig;", "get${kind}Blocks", "Ljava/util/List;").prepend(
                """
                    invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """,
            )
        }
    }
}

@Suppress("unused")
val capCutUsRegion = bytecodePatch(
    name = "CapCut Spoof US Region",
    description = "Report the United States as the SIM, network, system and app region. Your network address is unchanged.",
    default = false,
) {
    compatibleWith(capCut)
    category("05 · Connectivity")
    execute {
        val locale = "Lcom/vega/core/utils/FlavorLocale;"
        val context = "Landroid/content/Context;"
        listOf(
            Target(locale, "b", "Ljava/lang/String;"),
            Target(locale, "c", "Ljava/lang/String;", context),
            Target(locale, "d", "Ljava/lang/String;", context),
            Target(locale, "e", "Ljava/lang/String;", context),
            Target(locale, "g", "Ljava/lang/String;"),
            Target(locale, "k", "Ljava/lang/String;"),
        ).forEach { it.prepend("const-string v0, \"US\"\nreturn-object v0") }
    }
}

@Suppress("unused")
val capCutEffectCompatibility = bytecodePatch(
    name = "CapCut Effects Compatibility",
    description = "Request effects as a desktop client without the device ID. Try only if effects fail to load.",
    default = false,
) {
    compatibleWith(capCut)
    category("05 · Connectivity")
    execute {
        val config = "Lcom/ss/android/ugc/effectmanager/EffectConfiguration"
        val builder = "$config\$Builder;"
        Target(builder, "platform", builder, "Ljava/lang/String;").prepend("const-string p1, \"windows\"")
        Target(builder, "deviceId", builder, "Ljava/lang/String;").prepend("const-string p1, \"0\"")
        Target("$config;", "setDeviceId", "V", "Ljava/lang/String;").prepend("const-string p1, \"0\"")
    }
}

@Suppress("unused")
val capCutAssetHosts = bytecodePatch(
    name = "CapCut Allow Asset Hosts",
    description = "Let CapCut API and asset domains pass the built-in network domain filter. Other domains keep the original rules.",
    default = false,
) {
    compatibleWith(capCut)
    category("05 · Connectivity")
    extendWith("extensions/capcut.mpe")
    execute {
        val filter = Target(
            "Lcom/bytedance/helios/network/pipeline/ValidDomainManager;", "d", "Z",
            "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/util/Set;",
        )
        filter.matchAll(1..1)
        val method = filter.method
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $RULES->isAssetHost(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :policy
                return v0
            """,
            ExternalLabel("policy", method.getInstruction(0)),
        )
    }
}

@Suppress("unused")
val capCutPackageWarning = bytecodePatch(
    name = "CapCut Skip Unsafe Package Warning",
    description = "Block the local unsafe-package page and do not save the verdict. The warning sent by the server still appears on 20.8.0.",
    default = false,
) {
    compatibleWith(capCut)
    category("02 · Packaging")
    extendWith("extensions/capcut.mpe")
    execute {
        val opener = Target(
            "Lcom/vega/core/ext/FunctionKt;", "j", "Z",
            "Landroid/content/Context;", "Ljava/lang/String;", "Z", "Lorg/json/JSONObject;",
            "Landroid/content/Intent;", "Landroid/os/Bundle;",
        )
        opener.matchAll(1..1)
        val method = opener.method
        // Reporting the link as handled keeps callers from trying another route.
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $RULES->isPackageWarning(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :open
                return v0
            """,
            ExternalLabel("open", method.getInstruction(0)),
        )
        Target("Lcom/vega/launcher/network/interceptors/CrackingInterceptor;", "c", "V", "I").returnNothing()
    }
}

@Suppress("unused")
val capCutAlternateEndpoints = bytecodePatch(
    name = "CapCut Alternate API Endpoints",
    description = "Use the v2-boot hosts for editor, template, commerce and account requests. Stopped content from loading in testing; leave off unless the default hosts are blocked.",
    default = false,
) {
    compatibleWith(capCut)
    category("05 · Connectivity")
    execute {
        val owners = mutableSetOf<String>()
        classDefForEach { cls ->
            val named = cls.methods.any { method ->
                method.implementation?.instructions?.any {
                    val text = ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                    text != null && alternateEndpoint(text) != null
                } == true
            }
            if (named) owners.add(cls.type)
        }
        val found = mutableSetOf<String>()
        for (owner in owners) {
            for (method in mutableClassDefBy(owner).methods) {
                val code = method.implementation?.instructions?.toList() ?: continue
                code.forEachIndexed { index, instruction ->
                    val text = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                    val changed = text?.let(::alternateEndpoint) ?: return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    val escaped = changed.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                    method.replaceInstruction(index, "const-string/jumbo v$register, \"$escaped\"")
                    alternateServices.filter { "$it-v2-boot.capcutapi.com" in changed }.forEach(found::add)
                }
            }
        }
        val missing = alternateServices - found
        if (missing.isNotEmpty()) throw PatchException("CapCut: no endpoint found for $missing")
    }
}
