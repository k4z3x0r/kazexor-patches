// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.cloudflare

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.booleanOption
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

private fun String.escapeSmali(): String =
    replace("\\", "\\\\").replace("\"", "\\\"")

// ---------------------------------------------------------------------------
// Telemetry & Crash Reporting
// ---------------------------------------------------------------------------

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

private val analyticsService3Invoke = Fingerprint(
    definingClass = "Lcom/cloudflare/app/domain/analytics/AnalyticsService\$3;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

private val analyticsService7Invoke = Fingerprint(
    definingClass = "Lcom/cloudflare/app/domain/analytics/AnalyticsService\$7;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

val cloudflareDisableAnalytics = patch(
    name = "1.1.1.1 Disable Analytics & Telemetry",
    description = "Disables Firebase Analytics screen tracking and internal AnalyticsService telemetry events while preserving WARP connectivity.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Privacy")
    execute {
        analyticsSetCurrentScreen.method.addInstructions(0, "return-void")
        analyticsService3Invoke.method.addInstructions(
            0,
            """
            sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object v0
            """.trimIndent(),
        )
        analyticsService7Invoke.method.addInstructions(
            0,
            """
            sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object v0
            """.trimIndent(),
        )
    }
}

val cloudflareDisableCrashReporting = patch(
    name = "1.1.1.1 Disable Crash Reporting",
    description = "Disables Firebase Crashlytics exception recording and unsent report uploads.",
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

// ---------------------------------------------------------------------------
// Security & Network Configuration
// ---------------------------------------------------------------------------

private val certPinnerCheckList = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

private val certPinnerCheckArray = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "[Ljava/security/cert/Certificate;"),
)

private val certPinnerCheckOkhttp = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check\$okhttp",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
)

val cloudflareDisableSslPinning = patch(
    name = "1.1.1.1 Disable SSL Pinning",
    description = "Neutralizes OkHttp CertificatePinner checks for local TLS inspection.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    execute {
        certPinnerCheckList.method.addInstructions(0, "return-void")
        certPinnerCheckArray.method.addInstructions(0, "return-void")
        certPinnerCheckOkhttp.method.addInstructions(0, "return-void")
    }
}

private val httpsCallHandlerInvoke = Fingerprint(
    definingClass = "Lcom/cloudflare/app/vpnservice/resolvers/overhttps/HttpsCallHandler\$dnsCall\$1;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

val cloudflareBypassSniCensorship = patch(
    name = "1.1.1.1 Bypass SNI Censorship",
    description = "Overrides the DoH SNI host on DnsCallData to evade SNI-based filtering.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    val sniHostOption = stringOption(
        key = "sniHost",
        default = "cloudflare-dns.com",
        title = "SNI host",
        description = "TLS SNI host used for DoH requests.",
    )
    execute {
        val host = sniHostOption.value?.trim().orEmpty().ifEmpty { "cloudflare-dns.com" }.escapeSmali()
        val m = httpsCallHandlerInvoke.method
        val insns = m.implementation!!.instructions
        val targetIdx = insns.indexOfFirst { it.toString().contains("DnsCallData;->j") }
        val insertAt = if (targetIdx >= 0) targetIdx + 1 else 2
        m.addInstructions(
            insertAt,
            """
            const-string v3, "$host"
            iput-object v3, p1, Lcom/cloudflare/common/packets/DnsCallData;->j:Ljava/lang/String;
            """.trimIndent(),
        )
    }
}

private val httpsResolverProviderConvert = Fingerprint(
    definingClass = "Lcom/cloudflare/app/vpnservice/address/HttpsResolverAddressProvider;",
    name = "c",
    returnType = "Ljava/util/LinkedHashSet;",
    parameters = listOf("Ljava/util/Set;"),
)

val cloudflareCustomDnsResolverHost = patch(
    name = "1.1.1.1 Custom DNS Resolver Host",
    description = "Replaces the DoH resolver host list with a custom DNS-over-HTTPS host.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    val resolverHostOption = stringOption(
        key = "resolverHost",
        default = "1.1.1.1",
        title = "Custom DoH host",
        description = "Custom DNS-over-HTTPS resolver hostname or IP.",
    )
    execute {
        val host = resolverHostOption.value?.trim().orEmpty().ifEmpty { "1.1.1.1" }.escapeSmali()
        httpsResolverProviderConvert.method.addInstructions(
            0,
            """
            new-instance v0, Ljava/util/LinkedHashSet;
            invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V
            const-string v1, "$host"
            invoke-virtual {v0, v1}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z
            return-object v0
            """.trimIndent(),
        )
    }
}

private val appConfigurationInit = Fingerprint(
    definingClass = "Lcom/cloudflare/app/data/warpapi/AppConfiguration;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Lcom/cloudflare/app/domain/warp/AppMode;",
        "Lcom/cloudflare/app/data/warpapi/ServiceMode;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Ljava/util/List;",
        "Ljava/util/List;",
        "Ljava/util/List;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Luniffi/warp_mobile/WarpTunnelProtocol;",
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/PostQuantumSupport;",
        "Ljava/util/List;",
        "Ljava/util/List;",
    ),
)

val cloudflareEndpointOverrides = patch(
    name = "1.1.1.1 Endpoint Overrides",
    description = "Overrides DoH, WARP, and API endpoints on AppConfiguration.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    val dohOption = stringOption(
        key = "overrideDohEndpoint",
        default = "",
        title = "DoH endpoint override",
        description = "Optional DoH endpoint override (leave blank to keep default).",
    )
    val warpOption = stringOption(
        key = "overrideWarpEndpoint",
        default = "",
        title = "WARP endpoint override",
        description = "Optional WARP endpoint host:port override (leave blank to keep default).",
    )
    val apiOption = stringOption(
        key = "overrideApiEndpoint",
        default = "",
        title = "API endpoint override",
        description = "Optional API endpoint override (leave blank to keep default).",
    )
    execute {
        val doh = dohOption.value?.trim().orEmpty().escapeSmali()
        val warp = warpOption.value?.trim().orEmpty().escapeSmali()
        val api = apiOption.value?.trim().orEmpty().escapeSmali()
        val sb = StringBuilder()
        if (doh.isNotEmpty()) {
            sb.appendLine("""const-string v4, "$doh"""")
            sb.appendLine("""iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->r:Ljava/lang/String;""")
        }
        if (warp.isNotEmpty()) {
            sb.appendLine("""const-string v4, "$warp"""")
            sb.appendLine("""iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->s:Ljava/lang/String;""")
        }
        if (api.isNotEmpty()) {
            sb.appendLine("""const-string v4, "$api"""")
            sb.appendLine("""iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->t:Ljava/lang/String;""")
        }
        val code = sb.toString().trim()
        if (code.isNotEmpty()) {
            val m = appConfigurationInit.method
            m.addInstructions(m.implementation!!.instructions.lastIndex, code)
        }
    }
}

private val familiesBlockTypeFlowableInvoke = Fingerprint(
    definingClass = "Lcom/cloudflare/app/domain/resolver/FamiliesBlockTypeStore\$familiesBlockTypeFlowable\$1;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

val cloudflareForceFamiliesBlockType = patch(
    name = "1.1.1.1 Force Families Block Type",
    description = "Forces 1.1.1.1 for Families DNS filtering mode (BLOCK_MALWARE or BLOCK_MALWARE_ADULT).",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    val blockTypeOption = stringOption(
        key = "familiesBlockType",
        default = "BLOCK_MALWARE",
        title = "Families block type",
        description = "BLOCK_MALWARE, BLOCK_MALWARE_ADULT, or NONE.",
    )
    execute {
        val selected = when (blockTypeOption.value?.trim()?.uppercase()) {
            "BLOCK_MALWARE_ADULT" -> "BLOCK_MALWARE_ADULT"
            "NONE" -> "NONE"
            else -> "BLOCK_MALWARE"
        }
        familiesBlockTypeFlowableInvoke.method.addInstructions(
            0,
            """
            sget-object v0, Lcom/cloudflare/app/domain/resolver/FamiliesBlockType;->$selected:Lcom/cloudflare/app/domain/resolver/FamiliesBlockType;
            return-object v0
            """.trimIndent(),
        )
    }
}

val cloudflarePostQuantumToggle = patch(
    name = "1.1.1.1 Post-Quantum Toggle",
    description = "Enables or disables post-quantum cryptography support on AppConfiguration.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    val pqEnabledOption = booleanOption(
        key = "postQuantumEnabled",
        default = true,
        title = "Enable Post-Quantum",
        description = "Forces PostQuantumSupport to ENABLED (or DISABLED when false).",
    )
    execute {
        val state = if (pqEnabledOption.value == true) "ENABLED" else "DISABLED"
        val m = appConfigurationInit.method
        m.addInstructions(
            m.implementation!!.instructions.lastIndex,
            """
            sget-object v4, Lcom/cloudflare/app/data/warpapi/PostQuantumSupport;->$state:Lcom/cloudflare/app/data/warpapi/PostQuantumSupport;
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->x:Lcom/cloudflare/app/data/warpapi/PostQuantumSupport;
            """.trimIndent(),
        )
    }
}

private val tunnelProtocolViewModelSet = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/TunnelProtocolViewModel;",
    name = "c",
    returnType = "V",
    parameters = listOf("Luniffi/warp_mobile/WarpTunnelProtocol;"),
)

val cloudflareTunnelProtocolPicker = patch(
    name = "1.1.1.1 Tunnel Protocol Picker",
    description = "Forces or unlocks tunnel protocol selection (WIREGUARD or MASQUE).",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Network")
    val protocolOption = stringOption(
        key = "tunnelProtocol",
        default = "MASQUE",
        title = "Tunnel protocol",
        description = "MASQUE or WIREGUARD.",
    )
    execute {
        val proto = when (protocolOption.value?.trim()?.uppercase()) {
            "WIREGUARD" -> "WIREGUARD"
            else -> "MASQUE"
        }
        val m = appConfigurationInit.method
        m.addInstructions(
            m.implementation!!.instructions.lastIndex,
            """
            sget-object v4, Luniffi/warp_mobile/WarpTunnelProtocol;->$proto:Luniffi/warp_mobile/WarpTunnelProtocol;
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->v:Luniffi/warp_mobile/WarpTunnelProtocol;
            """.trimIndent(),
        )
        tunnelProtocolViewModelSet.method.addInstructions(
            0,
            "sget-object p1, Luniffi/warp_mobile/WarpTunnelProtocol;->$proto:Luniffi/warp_mobile/WarpTunnelProtocol;",
        )
    }
}

// ---------------------------------------------------------------------------
// Account, Managed Modes & Posture
// ---------------------------------------------------------------------------

private val accountDataInit = Fingerprint(
    definingClass = "Lcom/cloudflare/app/data/warpapi/AccountData;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/WarpPlusState;",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;",
        "Lorg/threeten/bp/LocalDateTime;",
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/Managed;",
        "Lcom/cloudflare/app/data/warpapi/AccountRole;",
    ),
)

val cloudflareSpoofWarpPlusUi = patch(
    name = "1.1.1.1 Spoof WARP+ Unlimited UI",
    description = "Forces WarpPlusState to UNLIMITED on every AccountData instance by intercepting the primary constructor before the account type field is written.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Account")
    execute {
        accountDataInit.method.addInstructions(
            0,
            "sget-object p2, Lcom/cloudflare/app/data/warpapi/WarpPlusState;->UNLIMITED:Lcom/cloudflare/app/data/warpapi/WarpPlusState;",
        )
    }
}

private val rolePermissionsInit = Fingerprint(
    definingClass = "Lcom/cloudflare/app/domain/warp/account/RolePermissions;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Z", "Z", "Z", "Z"),
)

val cloudflareBypassManageDevicesGate = patch(
    name = "1.1.1.1 Bypass Manage-Devices Gate",
    description = "Grants all RolePermissions flags (change/rotate key, delete/rename devices, manage subscription) in the RolePermissions constructor.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Account")
    execute {
        rolePermissionsInit.method.addInstructions(
            0,
            """
            const/4 p1, 0x1
            const/4 p2, 0x1
            const/4 p3, 0x1
            const/4 p4, 0x1
            const/4 p5, 0x1
            """.trimIndent(),
        )
    }
}

private val warpSettingsViewStateCombine = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/WarpSettingsViewModel\$viewStateObservable\$1;",
    name = "h",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
)

val cloudflareUnlockManagedConnectionModes = patch(
    name = "1.1.1.1 Unlock Managed Connection Modes",
    description = "Clears switchLocked/managedMode restrictions on AppConfiguration and keeps connection mode switches enabled in WarpSettingsViewModel.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Account")
    execute {
        val m = appConfigurationInit.method
        m.addInstructions(
            m.implementation!!.instructions.lastIndex,
            """
            sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->k:Ljava/lang/Boolean;
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->m:Ljava/lang/Boolean;
            sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->n:Ljava/lang/Boolean;
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->q:Ljava/lang/Boolean;
            """.trimIndent(),
        )
        val viewStateMethod = warpSettingsViewStateCombine.method
        val insns = viewStateMethod.implementation!!.instructions
        val initIdx = insns.indexOfFirst { it.toString().contains("WarpSettingsViewModel\$ViewState;-><init>") }
        if (initIdx > 0) {
            viewStateMethod.addInstructions(initIdx, "const/4 v4, 0x0")
        }
    }
}

private val devicePostureRulesInit = Fingerprint(
    definingClass = "Lcom/cloudflare/app/domain/deviceposture/DevicePostureRulesAndChecks;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/PostureCheckResult;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/PlatformMatch;",
    ),
)

val cloudflareManagedDevicePostureBypass = patch(
    name = "1.1.1.1 Managed Device Posture Bypass",
    description = "Clears posture check payloads and disables managed posture enforcement.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Account")
    execute {
        devicePostureRulesInit.method.addInstructions(
            0,
            """
            const/4 p2, 0x0
            const/4 p3, 0x0
            const/4 p4, 0x0
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// UI, Notifications & Update Nag
// ---------------------------------------------------------------------------

private val appUpdateCheck = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/appupdate/AppUpdateManager;",
    name = "g",
    returnType = "V",
    parameters = listOf("Lcom/cloudflare/app/presentation/main/MainActivity;"),
)

private val appUpdateStartFlow = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/appupdate/AppUpdateManager;",
    name = "h",
    returnType = "V",
    parameters = listOf("Landroidx/appcompat/app/AppCompatActivity;"),
)

val cloudflareDisableUpdateNag = patch(
    name = "1.1.1.1 Disable Update Nag",
    description = "Disables Google Play in-app update checks and update flow prompts.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
    execute {
        appUpdateCheck.method.addInstructions(0, "return-void")
        appUpdateStartFlow.method.addInstructions(0, "return-void")
    }
}

private val warpUnlimitedInterstitialOnCreate = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/WarpUnlimitedInterstitialActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val warpReferralUrlProvider = Fingerprint(
    definingClass = "Lcom/cloudflare/app/domain/warp/invite/WarpReferralManager;",
    name = "b",
    returnType = "Lio/reactivex/Single;",
    parameters = emptyList(),
)

private val accountPersonalOnViewCreated = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/account/AccountPersonalFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

val cloudflareHideUpsellAndReferralUi = patch(
    name = "1.1.1.1 Hide Upsell & Referral UI",
    description = "Closes WARP+ upsell interstitials immediately, hides the Account referral banner, and suppresses referral URL generation.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
    execute {
        val m = warpUnlimitedInterstitialOnCreate.method
        val insns = m.implementation!!.instructions
        val superIdx = insns.indexOfFirst { it.toString().contains("->onCreate(") }
        val insertAt = if (superIdx >= 0) superIdx + 1 else 0
        m.addInstructions(
            insertAt,
            """
            invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            return-void
            """.trimIndent(),
        )
        warpReferralUrlProvider.method.addInstructions(
            0,
            """
            invoke-static {}, Lio/reactivex/Single;->never()Lio/reactivex/Single;
            move-result-object v0
            return-object v0
            """.trimIndent(),
        )
        val fragMethod = accountPersonalOnViewCreated.method
        val fragInsns = fragMethod.implementation!!.instructions
        val shareFieldIdx = fragInsns.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
            ref?.definingClass == "Lcom/cloudflare/app/databinding/FragmentAccountPersonalBinding;" && ref.name == "h"
        }
        if (shareFieldIdx >= 0) {
            fragMethod.addInstructions(
                shareFieldIdx + 1,
                """
                const/16 v4, 0x8
                invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V
                """.trimIndent(),
            )
        }
    }
}

private val notificationsFactoryBuilder = Fingerprint(
    definingClass = "Lcom/cloudflare/app/vpnservice/notification/NotificationsFactory;",
    name = "b",
    returnType = "Landroidx/core/app/NotificationCompat\$Builder;",
    parameters = listOf("Landroid/content/Context;"),
)

val cloudflareQuietVpnNotification = patch(
    name = "1.1.1.1 Quiet VPN Notification",
    description = "Lowers the VpnService notification channel importance to IMPORTANCE_MIN and silences alert sounds.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
    execute {
        val m = notificationsFactoryBuilder.method
        val insns = m.implementation!!.instructions
        val createChannelIdx = insns.indexOfFirst {
            it.toString().contains("Lcom/google/firebase/heartbeatinfo/d;->z(")
        }
        if (createChannelIdx >= 0) {
            m.addInstructions(
                createChannelIdx + 2,
                """
                const/4 v1, 0x1
                invoke-virtual {v0, v1}, Landroid/app/NotificationChannel;->setImportance(I)V
                const/4 v1, 0x0
                invoke-virtual {v0, v1, v1}, Landroid/app/NotificationChannel;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)V
                """.trimIndent(),
            )
        }
    }
}

private val notificationsFactoryBuild = Fingerprint(
    definingClass = "Lcom/cloudflare/app/vpnservice/notification/NotificationsFactory;",
    name = "a",
    returnType = "Landroid/app/Notification;",
    parameters = listOf("Landroid/content/Context;", "I", "Z"),
)

val cloudflareTurnOffAction = patch(
    name = "1.1.1.1 Turn-Off Action",
    description = "Always includes the disconnect/turn-off action button in the VPN status notification.",
    default = true,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
    execute {
        notificationsFactoryBuild.method.addInstructions(0, "const/4 p2, 0x0")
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

private val connectionOptionsOnCreate = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/ConnectionOptionsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val connectionOptionsVmInit = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/ConnectionOptionsViewModel;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/cloudflare/app/domain/warp/WarpKeyRotator;",
        "Lcom/cloudflare/app/data/WarpDataStore;",
        "Lcom/cloudflare/app/domain/warp/WarpSettingsManager;",
        "Lcom/cloudflare/app/vpnservice/fallback/FallbackSettingsStore;",
        "Lcom/cloudflare/app/domain/warp/AppModeStore;",
    ),
)

private val pauseViewModelOptions = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/main/maincontrol/pause/PauseViewModel;",
    name = "c",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Z"),
)

val cloudflareUnlockHiddenConnectionOptions = patch(
    name = "1.1.1.1 Unlock Hidden Connection Options",
    description = "Reveals all hidden ConnectionOptionsActivity rows (including Tunnel Protocol and advanced reset/debug controls) and unlocks the debug 3-second pause duration.",
    default = false,
) {
    compatibleWith(target)
    category("1.1.1.1 · Appearance")
    execute {
        val vmMethod = connectionOptionsVmInit.method
        vmMethod.addInstructions(
            vmMethod.implementation!!.instructions.lastIndex,
            """
            const/4 v0, 0x0
            iput-boolean v0, p0, Lcom/cloudflare/app/presentation/settings/ConnectionOptionsViewModel;->k:Z
            iput-boolean v0, p0, Lcom/cloudflare/app/presentation/settings/ConnectionOptionsViewModel;->l:Z
            """.trimIndent(),
        )
        val actMethod = connectionOptionsOnCreate.method
        val insns = actMethod.implementation!!.instructions
        val gateIndices = insns.indices.filter { insns[it].toString().contains("ConnectionOptionsViewModel;->c()") }
        if (gateIndices.size >= 2) {
            // Second gate (0288): if-nez v1 -> force v1 = 1 to reveal binding.n / binding.g / g(2)
            actMethod.addInstructions(gateIndices[1] + 2, "const/4 v1, 0x1")
        }
        if (gateIndices.isNotEmpty()) {
            // First gate (0135): if-eqz v1 -> force v1 = 0 to reveal binding.l / binding.m / binding.k
            actMethod.addInstructions(gateIndices[0] + 2, "const/4 v1, 0x0")
        }
        val pauseMethod = pauseViewModelOptions.method
        val pauseInsns = pauseMethod.implementation!!.instructions
        val buildTypeIdx = pauseInsns.indexOfFirst { it.toString().contains("BuildTypeHelperKt;->a(") }
        if (buildTypeIdx >= 0) {
            pauseMethod.addInstructions(buildTypeIdx + 2, "const/4 v1, 0x1")
        }
    }
}


private val warpSettingsOnCreate = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/WarpSettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val settingsActivityOnCreate = Fingerprint(
    definingClass = "Lcom/cloudflare/app/presentation/settings/SettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

val cloudflareControlHub = patch(
    name = "1.1.1.1 Control Hub & Trace Studio",
    description = "Adds an in-app 1.1.1.1 Control Hub in Settings for live DoH/SNI/WARP endpoint overrides and /cdn-cgi/trace POP & Post-Quantum inspection.",
    default = true,
) {
    compatibleWith(target)
    extendWith("extensions/cloudflare.mpe")
    category("1.1.1.1 · Appearance")
    execute {
        val warpMethod = warpSettingsOnCreate.method
        warpMethod.addInstructions(
            warpMethod.implementation!!.instructions.lastIndex,
            "invoke-static {p0}, Lapp/zaxor/extension/cloudflare/CloudflareHooks;->attachSettingsRow(Landroid/app/Activity;)V",
        )
        val settingsMethod = settingsActivityOnCreate.method
        settingsMethod.addInstructions(
            settingsMethod.implementation!!.instructions.lastIndex,
            "invoke-static {p0}, Lapp/zaxor/extension/cloudflare/CloudflareHooks;->attachSettingsRow(Landroid/app/Activity;)V",
        )
        val cfgMethod = appConfigurationInit.method
        cfgMethod.addInstructions(
            cfgMethod.implementation!!.instructions.lastIndex,
            """
            iget-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->r:Ljava/lang/String;
            invoke-static {v4}, Lapp/zaxor/extension/cloudflare/CloudflareHooks;->resolveDohHost(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v4
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->r:Ljava/lang/String;
            iget-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->s:Ljava/lang/String;
            invoke-static {v4}, Lapp/zaxor/extension/cloudflare/CloudflareHooks;->resolveWarpEndpoint(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v4
            iput-object v4, p0, Lcom/cloudflare/app/data/warpapi/AppConfiguration;->s:Ljava/lang/String;
            """.trimIndent(),
        )
    }
}
