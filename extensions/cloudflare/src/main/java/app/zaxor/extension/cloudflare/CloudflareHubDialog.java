// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.cloudflare;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraTokens;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class CloudflareHubDialog {
    private static final String APP_NAME = "1.1.1.1 X0R";
    private static final String KEY_PAUSED = "paused";
    private static final String KEY_PREFIX_ON = "feat_";

    private CloudflareHubDialog() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        CloudflareHooks.init(activity);
        AuroraControlHub.show(activity, new Host(activity), null);
    }

    static final class Host extends AuroraControlHub.Host {
        private final Activity activity;
        private final SharedPreferences prefs;

        Host(Activity activity) {
            this.activity = activity;
            this.prefs = CloudflareHooks.prefs(activity);
        }

        @Override
        public AuroraTokens.BrandSpec brand() {
            return new AuroraTokens.BrandSpec(
                APP_NAME,
                "WARP+ · DNS · Trace Studio",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(activity),
                0xFFF38020,
                0xFFFB923C,
                0xFF2563EB,
                "https://github.com/K4Z3X0R/kazexor-patches",
                new String[]{"Aurora v7.0", "1.1.1.1 22-Patch Suite (GPL-3.0)"}
            );
        }

        @Override
        public List<AuroraControlHub.Section> sections() {
            List<AuroraControlHub.Feature> net = Arrays.asList(
                new AuroraControlHub.Feature(
                    "cf_doh",
                    "Custom DoH Resolver Host",
                    "Override the DNS-over-HTTPS resolver host at runtime.",
                    CloudflareHooks.KEY_DOH_HOST
                ),
                new AuroraControlHub.Feature(
                    "cf_sni",
                    "SNI Censorship Bypass",
                    "Override TLS SNI host for DoH queries.",
                    CloudflareHooks.KEY_SNI_HOST
                ),
                new AuroraControlHub.Feature(
                    "cf_endpoint",
                    "WARP Endpoint Override",
                    "Override the WARP tunnel endpoint (host:port).",
                    CloudflareHooks.KEY_WARP_ENDPOINT
                )
            );
            List<AuroraControlHub.Feature> trace = Collections.singletonList(
                new AuroraControlHub.Feature(
                    "cf_trace",
                    "Live /cdn-cgi/trace Inspector",
                    "Inspect live Cloudflare POP, WARP status, IP, and Post-Quantum KEX.",
                    "trace"
                )
            );
            return Arrays.asList(
                new AuroraControlHub.Section("network", "DNS & Endpoint Overrides", net),
                new AuroraControlHub.Section("trace", "Trace & Diagnostics", trace)
            );
        }

        private static final String[] FEATURE_IDS = {"cf_doh", "cf_sni", "cf_endpoint", "cf_trace"};

        private static String titleFor(String tag) {
            if (CloudflareHooks.KEY_DOH_HOST.equals(tag)) return "Custom DoH Resolver Host";
            if (CloudflareHooks.KEY_SNI_HOST.equals(tag)) return "SNI Censorship Bypass";
            if (CloudflareHooks.KEY_WARP_ENDPOINT.equals(tag)) return "WARP Endpoint Override";
            return "Live /cdn-cgi/trace Inspector";
        }

        private static String detailFor(String tag) {
            if (CloudflareHooks.KEY_DOH_HOST.equals(tag)) return "Override DNS-over-HTTPS resolver host";
            if (CloudflareHooks.KEY_SNI_HOST.equals(tag)) return "Override TLS SNI host for DoH queries";
            if (CloudflareHooks.KEY_WARP_ENDPOINT.equals(tag)) return "Override WARP tunnel endpoint (host:port)";
            return "Inspect live POP, WARP status, IP, and Post-Quantum KEX";
        }

        @Override
        public boolean isEnabled(AuroraControlHub.Feature feature) {
            if (isPaused()) return false;
            return prefs.getBoolean(KEY_PREFIX_ON + feature.id(), true);
        }

        @Override
        public boolean setEnabled(AuroraControlHub.Feature feature, boolean on, Runnable rebuild) {
            if (isPaused()) return false;
            prefs.edit().putBoolean(KEY_PREFIX_ON + feature.id(), on).apply();
            return true;
        }

        @Override
        public boolean matches(AuroraControlHub.Feature feature, String query) {
            if (query == null || query.trim().isEmpty()) return true;
            String q = query.trim().toLowerCase(Locale.ROOT);
            String tag = String.valueOf(feature.tag());
            return titleFor(tag).toLowerCase(Locale.ROOT).contains(q)
                || detailFor(tag).toLowerCase(Locale.ROOT).contains(q);
        }

        @Override
        public boolean isPaused() {
            return prefs.getBoolean(KEY_PAUSED, false);
        }

        @Override
        public void setPaused(boolean value, Runnable rebuild) {
            prefs.edit().putBoolean(KEY_PAUSED, value).apply();
        }

        @Override
        public void setAllEnabled(boolean on) {
            if (isPaused()) return;
            SharedPreferences.Editor ed = prefs.edit();
            for (String id : FEATURE_IDS) {
                ed.putBoolean(KEY_PREFIX_ON + id, on);
            }
            ed.apply();
        }

        @Override
        public View details(AuroraControlHub.Feature feature, AuroraTokens.AuroraPalette p, Runnable rebuild) {
            if (!isEnabled(feature)) return null;
            int pad = dp(10);
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(pad, pad, pad, pad);

            String tag = String.valueOf(feature.tag());
            if ("trace".equals(tag)) {
                TextView out = new TextView(activity);
                out.setText("Tap below to query https://1.1.1.1/cdn-cgi/trace");
                out.setTextColor(p.textSecondary);
                out.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                out.setTypeface(Typeface.MONOSPACE);
                out.setPadding(pad, pad, pad, pad);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(p.cardElevated);
                bg.setCornerRadius(dp(8));
                out.setBackground(bg);
                box.addView(out);

                Button btn = new Button(activity);
                btn.setText("Run /cdn-cgi/trace");
                btn.setOnClickListener(v -> {
                    out.setText("Fetching https://1.1.1.1/cdn-cgi/trace ...");
                    CloudflareHooks.fetchTraceAsync(out::setText);
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = dp(8);
                box.addView(btn, lp);
                return box;
            }

            EditText input = new EditText(activity);
            input.setSingleLine(true);
            input.setHint(titleFor(tag));
            input.setText(prefs.getString(tag, ""));
            input.setTextColor(p.textPrimary);
            input.setHintTextColor(p.textSecondary);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    prefs.edit().putString(tag, s.toString().trim()).apply();
                }
            });
            box.addView(input);
            return box;
        }

        @Override
        public void registerIntegrations() {
            AuroraSafeMode.registerAppHandler(APP_NAME, (ctx, safe) ->
                prefs.edit().putBoolean(KEY_PAUSED, safe).apply());
            AuroraProfileBackup.registerAppAdapter(APP_NAME,
                AuroraProfileBackup.sharedPrefsAdapter("cloudflare_x0r_hub"));
        }

        private int dp(int v) {
            return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, activity.getResources().getDisplayMetrics()));
        }
    }
}
