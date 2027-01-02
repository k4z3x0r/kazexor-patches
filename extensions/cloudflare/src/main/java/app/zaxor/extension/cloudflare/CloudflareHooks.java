// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.cloudflare;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CloudflareHooks {
    private static final String PREFS_NAME = "cloudflare_x0r_hub";
    public static final String KEY_DOH_HOST = "doh_host";
    public static final String KEY_SNI_HOST = "sni_host";
    public static final String KEY_WARP_ENDPOINT = "warp_endpoint";
    public static final String KEY_TUNNEL_PROTOCOL = "tunnel_protocol";
    public static final String KEY_POST_QUANTUM = "post_quantum";

    private static volatile SharedPreferences prefs;
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();

    private CloudflareHooks() {}

    public interface TraceCallback {
        void onResult(String summary);
    }

    public static void init(Context context) {
        if (context == null) return;
        if (prefs == null) {
            Context app = context.getApplicationContext();
            prefs = (app != null ? app : context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    static SharedPreferences prefs(Context context) {
        init(context);
        return prefs;
    }

    public static void attachSettingsRow(Activity activity) {
        if (activity == null) return;
        init(activity);
        activity.getWindow().getDecorView().post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                activity,
                new AuroraExclusiveSettingsEntry.EntrySpec(
                    "1.1.1.1 X0R Hub",
                    "Runtime DNS/Endpoint overrides & /cdn-cgi/trace",
                    "X0R",
                    0xFFF38020,
                    0xFFFB923C,
                    false,
                    () -> CloudflareHubDialog.show(activity)
                )
            );
        });
    }

    public static String getPref(String key, String fallback) {
        SharedPreferences sp = prefs;
        if (sp == null) return fallback;
        if (sp.getBoolean("paused", false)) return fallback;
        String featKey = KEY_DOH_HOST.equals(key) ? "feat_cf_doh"
            : KEY_SNI_HOST.equals(key) ? "feat_cf_sni"
            : KEY_WARP_ENDPOINT.equals(key) ? "feat_cf_endpoint" : null;
        if (featKey != null && !sp.getBoolean(featKey, true)) return fallback;
        String val = sp.getString(key, null);
        if (val == null) return fallback;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    public static String resolveDohHost(String current) {
        return getPref(KEY_DOH_HOST, current);
    }

    public static String resolveSniHost(String current) {
        return getPref(KEY_SNI_HOST, current);
    }

    public static String resolveWarpEndpoint(String current) {
        return getPref(KEY_WARP_ENDPOINT, current);
    }

    public static void fetchTraceAsync(TraceCallback callback) {
        IO_EXECUTOR.execute(() -> {
            String result;
            HttpURLConnection conn = null;
            try {
                URL url = new URL("https://1.1.1.1/cdn-cgi/trace");
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestMethod("GET");
                int code = conn.getResponseCode();
                if (code == 200) {
                    StringBuilder raw = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            raw.append(line).append('\n');
                        }
                    }
                    result = formatTraceSummary(raw.toString());
                } else {
                    result = "HTTP " + code;
                }
            } catch (Exception e) {
                result = "Trace error: " + e.getClass().getSimpleName() + " (" + e.getMessage() + ")";
            } finally {
                if (conn != null) conn.disconnect();
            }
            String finalResult = result;
            new Handler(Looper.getMainLooper()).post(() -> callback.onResult(finalResult));
        });
    }

    static String formatTraceSummary(String raw) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String line : raw.split("\\r?\\n")) {
            int eq = line.indexOf('=');
            if (eq > 0) {
                fields.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            }
        }
        StringBuilder sb = new StringBuilder();
        appendField(sb, "POP (colo)", fields.get("colo"));
        appendField(sb, "WARP", fields.get("warp"));
        appendField(sb, "IP", fields.get("ip"));
        appendField(sb, "Location", fields.get("loc"));
        appendField(sb, "KEX (PQ)", fields.get("kex"));
        appendField(sb, "TLS", fields.get("tls"));
        appendField(sb, "SNI", fields.get("sni"));
        appendField(sb, "HTTP", fields.get("http"));
        return sb.length() > 0 ? sb.toString().trim() : raw.trim();
    }

    private static void appendField(StringBuilder sb, String label, String value) {
        if (value != null && !value.isEmpty()) {
            sb.append(label).append(": ").append(value).append('\n');
        }
    }
}
