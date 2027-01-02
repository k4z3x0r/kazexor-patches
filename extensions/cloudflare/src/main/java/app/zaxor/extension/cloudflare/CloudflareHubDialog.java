// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.cloudflare;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class CloudflareHubDialog {
    private static final int BG_SURFACE = 0xFF141821;
    private static final int BG_ELEVATED = 0xFF1E2430;
    private static final int TEXT_PRIMARY = 0xFFF4F6FA;
    private static final int TEXT_SECONDARY = 0xFFA0A8B8;

    private CloudflareHubDialog() {}

    public static void show(Activity activity) {
        SharedPreferences prefs = CloudflareHooks.prefs(activity);
        int pad = dp(activity, 18);

        ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(BG_SURFACE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView header = new TextView(activity);
        header.setText("1.1.1.1 Runtime Control Hub");
        header.setTextColor(TEXT_PRIMARY);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(header);

        TextView sub = new TextView(activity);
        sub.setText("Overrides apply dynamically on next DNS/WARP connection. Leave blank for default.");
        sub.setTextColor(TEXT_SECONDARY);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setPadding(0, dp(activity, 4), 0, dp(activity, 14));
        root.addView(sub);

        EditText dohInput = addInput(activity, root, "Custom DoH Host (e.g. 1.1.1.1)",
            prefs.getString(CloudflareHooks.KEY_DOH_HOST, ""));
        EditText sniInput = addInput(activity, root, "SNI Override (e.g. cloudflare-dns.com)",
            prefs.getString(CloudflareHooks.KEY_SNI_HOST, ""));
        EditText warpInput = addInput(activity, root, "WARP Endpoint (e.g. 162.159.192.1:2408)",
            prefs.getString(CloudflareHooks.KEY_WARP_ENDPOINT, ""));

        TextView traceOutput = new TextView(activity);
        traceOutput.setText("Tap 'Run /cdn-cgi/trace' to inspect live POP, WARP, and PQ KEX.");
        traceOutput.setTextColor(TEXT_SECONDARY);
        traceOutput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        traceOutput.setTypeface(Typeface.MONOSPACE);
        traceOutput.setPadding(dp(activity, 10), dp(activity, 10), dp(activity, 10), dp(activity, 10));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(BG_ELEVATED);
        cardBg.setCornerRadius(dp(activity, 10));
        traceOutput.setBackground(cardBg);
        LinearLayout.LayoutParams traceLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        traceLp.topMargin = dp(activity, 12);
        root.addView(traceOutput, traceLp);

        Button traceBtn = new Button(activity);
        traceBtn.setText("Run /cdn-cgi/trace");
        traceBtn.setOnClickListener(v -> {
            traceOutput.setText("Fetching https://1.1.1.1/cdn-cgi/trace ...");
            CloudflareHooks.fetchTraceAsync(traceOutput::setText);
        });
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(activity, 10);
        root.addView(traceBtn, btnLp);

        new AlertDialog.Builder(activity)
            .setView(scroll)
            .setPositiveButton("Save", (d, w) -> {
                prefs.edit()
                    .putString(CloudflareHooks.KEY_DOH_HOST, dohInput.getText().toString().trim())
                    .putString(CloudflareHooks.KEY_SNI_HOST, sniInput.getText().toString().trim())
                    .putString(CloudflareHooks.KEY_WARP_ENDPOINT, warpInput.getText().toString().trim())
                    .apply();
            })
            .setNeutralButton("Reset", (d, w) -> prefs.edit().clear().apply())
            .setNegativeButton("Close", null)
            .show();
    }

    private static EditText addInput(Activity activity, LinearLayout parent, String hint, String value) {
        TextView label = new TextView(activity);
        label.setText(hint);
        label.setTextColor(TEXT_PRIMARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setPadding(0, dp(activity, 8), 0, dp(activity, 4));
        parent.addView(label);

        EditText edit = new EditText(activity);
        edit.setText(value);
        edit.setHint(hint);
        edit.setSingleLine(true);
        edit.setTextColor(TEXT_PRIMARY);
        edit.setHintTextColor(TEXT_SECONDARY);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        parent.addView(edit);
        return edit;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics()));
    }
}
