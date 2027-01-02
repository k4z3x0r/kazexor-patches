// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraTokens;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Aurora v7.0 Control Hub for Tinder X0R with 12 live switches across 4 sections.
 */
public final class TinderControlHub implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "tinder.x0r.pill";
    private static final String PREFS_NAME = "tinder_x0r";
    private static final String KEY_MASK = "enabled_mask";
    private static final String KEY_INTERVAL = "auto_swipe_ms";
    private static final String KEY_STALE_DAYS = "unmatch_stale_days";
    private static final String KEY_PAUSED = "paused";

    static final int BIT_PILL = 1;
    static final int BIT_REWIND = 1 << 1;
    static final int BIT_UNBLUR = 1 << 2;
    static final int BIT_DISTANCE = 1 << 3;
    static final int BIT_PAYWALLS = 1 << 4;
    static final int BIT_ADS = 1 << 5;
    static final int BIT_BANNERS = 1 << 6;
    static final int BIT_TYPING = 1 << 7;
    static final int BIT_SHARES = 1 << 8;
    static final int BIT_CONSENT = 1 << 9;
    static final int BIT_TRACKING = 1 << 10;

    private static final int DEFAULT_MASK =
        BIT_PILL | BIT_REWIND | BIT_UNBLUR | BIT_DISTANCE |
        BIT_PAYWALLS | BIT_ADS | BIT_BANNERS | BIT_TYPING |
        BIT_SHARES | BIT_CONSENT | BIT_TRACKING;

    private static SharedPreferences prefs;
    private static volatile int enabledMask = DEFAULT_MASK;
    private static volatile boolean paused = false;
    private boolean pendingShortcut;
    private boolean shortcutRequested;

    enum SectionDef {
        UNLOCKS("unlocks", "Auto-Swipe & Unlocks", "Auto-Swipe & M\u1edf kh\u00f3a"),
        ADS_PAYWALLS("ads_paywalls", "Ads & Paywalls", "Qu\u1ea3ng c\u00e1o & T\u01b0\u1eddng ph\u00ed"),
        PRIVACY("privacy", "Privacy & Telemetry", "Quy\u1ec1n ri\u00eang t\u01b0 & Theo d\u00f5i"),
        HUB("hub", "Control Hub", "Giao di\u1ec7n Hub");

        final String id;
        final String enTitle;
        final String viTitle;

        SectionDef(String id, String enTitle, String viTitle) {
            this.id = id;
            this.enTitle = enTitle;
            this.viTitle = viTitle;
        }

        String title() {
            return AuroraI18n.localize(enTitle, viTitle);
        }
    }

    enum FeatureItem {
        AUTO_SWIPE(SectionDef.UNLOCKS, 0, "auto_swipe",
            "Auto-Swipe TURBO", "Auto-Swipe TURBO",
            "Toggle automatic right-swiping and tune speed (80-2000 ms)",
            "B\u1eadt/t\u1eaft qu\u1eb9t ph\u1ea3i t\u1ef1 \u0111\u1ed9ng v\u00e0 ch\u1ec9nh t\u1ed1c \u0111\u1ed9 (80-2000 ms)"),
        AUTO_UNMATCH(SectionDef.UNLOCKS, 0, "auto_unmatch",
            "Auto-Unmatch Non-Repliers", "H\u1ee7y t\u01b0\u01a1ng th\u00edch ng\u01b0\u1eddi kh\u00f4ng rep",
            "Scan matches and unmatch threads where your last message got no reply",
            "Qu\u00e9t v\u00e0 h\u1ee7y t\u01b0\u01a1ng th\u00edch c\u00e1c ca b\u1ea1n nh\u1eafn cu\u1ed1i nh\u01b0ng qu\u00e1 h\u1ea1n kh\u00f4ng rep"),
        UNLIMITED_REWIND(SectionDef.UNLOCKS, BIT_REWIND, "unlimited_rewind",
            "Unlimited Rewind", "Tua l\u1ea1i v\u00f4 h\u1ea1n (Rewind)",
            "Always allow rewinding the previous swipe",
            "Lu\u00f4n cho ph\u00e9p tua l\u1ea1i th\u1ebb v\u1eeba qu\u1eb9t"),
        UNBLUR_LIKES(SectionDef.UNLOCKS, BIT_UNBLUR, "unblur_likes",
            "Unblur Likes You", "B\u1ecf l\u00e0m m\u1edd Likes You",
            "Render Likes You & FastMatch preview avatars unblurred",
            "Hi\u1ec3n th\u1ecb r\u00f5 \u1ea3nh ng\u01b0\u1eddi \u0111\u00e3 th\u00edch b\u1ea1n"),
        ALWAYS_DISTANCE(SectionDef.UNLOCKS, BIT_DISTANCE, "always_distance",
            "Always Show Distance", "Lu\u00f4n hi\u1ec7n kho\u1ea3ng c\u00e1ch",
            "Show profile distance even when hidden",
            "Hi\u1ec3n th\u1ecb kho\u1ea3ng c\u00e1ch tr\u00ean m\u1ecdi h\u1ed3 s\u01a1"),

        DISABLE_PAYWALLS(SectionDef.ADS_PAYWALLS, BIT_PAYWALLS, "disable_paywalls",
            "Block Paywalls & Upsell Modals", "Ch\u1eb7n T\u01b0\u1eddng ph\u00ed & Upsell",
            "Skip paywall flow, Boost, Secret Admirer, Headless, Auto Top-Up & Rate prompts",
            "T\u1eaft Paywall, Boost, Secret Admirer, Auto Top-Up & h\u1ecfi \u0111\u00e1nh gi\u00e1"),
        DISABLE_ADS(SectionDef.ADS_PAYWALLS, BIT_ADS, "disable_ads",
            "Block Swipe & Video Ads", "Ch\u1eb7n Qu\u1ea3ng c\u00e1o & Video th\u01b0\u1edfng",
            "Block swipe-stack interstitials, rewarded-video sheets, Nimbus & Message ads",
            "Ch\u1eb7n qu\u1ea3ng c\u00e1o qu\u1eb9t th\u1ebb, video th\u01b0\u1edfng, Nimbus & tin nh\u1eafn QC"),
        HIDE_BANNERS(SectionDef.ADS_PAYWALLS, BIT_BANNERS, "hide_banners",
            "Hide Plan Banners & Offer Pills", "\u1ea8n Banner g\u00f3i & Offer Pill",
            "Hide subscription banners, Platinum upsell cards & premium settings",
            "\u1ea8n banner g\u00f3i c\u01b0\u1edbc, th\u1ebb Platinum & m\u1ee5c mua g\u00f3i trong Settings"),

        BLOCK_TYPING(SectionDef.PRIVACY, BIT_TYPING, "block_typing",
            "Block Typing Indicator", "\u1ea8n tr\u1ea1ng th\u00e1i \u0111ang g\u00f5",
            "Suppress outgoing typing heartbeats in chat",
            "Ch\u1eb7n g\u1eedi t\u00edn hi\u1ec7u \u0111ang nh\u1eadp tin nh\u1eafn"),
        CLEAN_SHARES(SectionDef.PRIVACY, BIT_SHARES, "clean_shares",
            "Clean Share Links", "L\u00e0m s\u1ea1ch link chia s\u1ebb",
            "Strip AppsFlyer tracking parameters from shared links",
            "G\u1ee1 tham s\u1ed1 theo d\u00f5i AppsFlyer kh\u1ecfi link chia s\u1ebb"),
        DISABLE_CONSENT(SectionDef.PRIVACY, BIT_CONSENT, "disable_consent",
            "Skip Consent Prompts", "B\u1ecf qua b\u1ea3ng Consent",
            "Auto-close CMP, TCF & consent dialogs",
            "T\u1ef1 \u0111\u00f3ng b\u1ea3ng h\u1ecfi \u0111\u1ed3ng \u00fd thu th\u1eadp d\u1eef li\u1ec7u"),
        DISABLE_TRACKING(SectionDef.PRIVACY, BIT_TRACKING, "disable_tracking",
            "Block Analytics & Sentry", "Ch\u1eb7n Analytics & Sentry",
            "Disable AppsFlyer, Firebase screen tracking & Sentry crash telemetry",
            "T\u1eaft AppsFlyer, Firebase screen tracking & Sentry telemetry"),

        FLOATING_PILL(SectionDef.HUB, BIT_PILL, "floating_pill",
            "Floating X0R Button", "N\u00fat n\u1ed5i X0R",
            "Show floating X0R button on screen to open Control Hub",
            "Hi\u1ec7n n\u00fat n\u1ed5i X0R tr\u00ean m\u00e0n h\u00ecnh \u0111\u1ec3 m\u1edf Control Hub");

        final SectionDef section;
        final int bit;
        final String id;
        final String enTitle;
        final String viTitle;
        final String enDetail;
        final String viDetail;

        FeatureItem(SectionDef section, int bit, String id, String enTitle, String viTitle, String enDetail, String viDetail) {
            this.section = section;
            this.bit = bit;
            this.id = id;
            this.enTitle = enTitle;
            this.viTitle = viTitle;
            this.enDetail = enDetail;
            this.viDetail = viDetail;
        }

        String title() {
            return AuroraI18n.localize(enTitle, viTitle);
        }

        String detail() {
            return AuroraI18n.localize(enDetail, viDetail);
        }
    }

    private static boolean active(int bit) {
        return (enabledMask & bit) != 0 && (bit == BIT_PILL || !paused);
    }

    public static boolean isUnlimitedRewind() { return active(BIT_REWIND); }
    public static boolean isUnblurLikes() { return active(BIT_UNBLUR); }
    public static boolean isAlwaysDistance() { return active(BIT_DISTANCE); }
    public static boolean isDisablePaywalls() { return active(BIT_PAYWALLS); }
    public static boolean isDisableAds() { return active(BIT_ADS); }
    public static boolean isHideBanners() { return active(BIT_BANNERS); }
    public static boolean isBlockTyping() { return active(BIT_TYPING); }
    public static boolean isCleanShares() { return active(BIT_SHARES); }
    public static boolean isDisableConsent() { return active(BIT_CONSENT); }
    public static boolean isDisableTracking() { return active(BIT_TRACKING); }

    public static synchronized void install(Application app) {
        try {
            if (app == null || prefs != null) {
                return;
            }
            SharedPreferences storage = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs = storage;
            enabledMask = storage.getInt(KEY_MASK, DEFAULT_MASK);
            paused = storage.getBoolean(KEY_PAUSED, false);
            int savedMs = storage.getInt(KEY_INTERVAL, TinderAutoSwipeHooks.getIntervalMs());
            TinderAutoSwipeHooks.setIntervalMs(savedMs);
            int savedDays = storage.getInt(KEY_STALE_DAYS, TinderAutoUnmatchHooks.getStaleDays());
            TinderAutoUnmatchHooks.setStaleDays(savedDays);
            app.registerActivityLifecycleCallbacks(new TinderControlHub());
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "TinderControlHub install skipped", error);
        }
    }

    public static void show(Activity a) {
        try {
            if (a == null || a.isFinishing() || a.isDestroyed() || prefs == null) {
                return;
            }
            AuroraControlHub.show(a, new Host(a), null);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "TinderControlHub show failed", error);
        }
    }

    private static void syncPill(Activity a) {
        View decor = a.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) {
            return;
        }
        FrameLayout root = (FrameLayout) decor;
        View old = root.findViewWithTag(TAG);
        if (!active(BIT_PILL)) {
            if (old != null) {
                root.removeView(old);
            }
            return;
        }
        if (old != null) {
            return;
        }
        TextView button = new TextView(a);
        button.setTag(TAG);
        button.setText("X0R");
        button.setContentDescription("Tinder X0R");
        button.setFocusable(true);
        button.setTextColor(0xffffffff);
        button.setBackgroundColor(0xfffe3c72);
        int pad = Math.round(10 * a.getResources().getDisplayMetrics().density);
        button.setMinWidth(4 * pad);
        button.setMinHeight(4 * pad);
        button.setGravity(Gravity.CENTER);
        button.setPadding(pad, pad, pad, pad);
        button.setOnClickListener(v -> show(a));
        root.addView(button, new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.CENTER_VERTICAL));
    }

    private static View speedControl(Context context, int pad) {
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        final TextView value = new TextView(context);
        value.setText(TinderAutoSwipeHooks.getIntervalMs() + "ms");
        value.setMinWidth(5 * pad);
        value.setGravity(Gravity.CENTER);
        SeekBar slider = new SeekBar(context);
        slider.setMax(2000);
        slider.setMin(80);
        slider.setProgress(TinderAutoSwipeHooks.getIntervalMs());
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                int clamped = Math.max(80, Math.min(progress, 2000));
                TinderAutoSwipeHooks.setIntervalMs(clamped);
                if (prefs != null) {
                    prefs.edit().putInt(KEY_INTERVAL, clamped).apply();
                }
                value.setText(clamped + "ms");
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        line.addView(slider, new LinearLayout.LayoutParams(0, 4 * pad, 1));
        line.addView(value);
        return line;
    }

    private static View staleDaysControl(Context context, int pad) {
        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        final TextView value = new TextView(context);
        value.setText(TinderAutoUnmatchHooks.getStaleDays() + "d");
        value.setMinWidth(4 * pad);
        value.setGravity(Gravity.CENTER);
        SeekBar slider = new SeekBar(context);
        slider.setMax(30);
        slider.setMin(1);
        slider.setProgress(TinderAutoUnmatchHooks.getStaleDays());
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                int clamped = Math.max(1, Math.min(progress, 30));
                TinderAutoUnmatchHooks.setStaleDays(clamped);
                if (prefs != null) {
                    prefs.edit().putInt(KEY_STALE_DAYS, clamped).apply();
                }
                value.setText(clamped + "d");
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        line.addView(slider, new LinearLayout.LayoutParams(0, 4 * pad, 1));
        line.addView(value);
        return line;
    }

    static final class Host extends AuroraControlHub.Host {
        private static final String APP_NAME = "Tinder X0R";
        private final Activity activity;

        Host(Activity activity) {
            this.activity = activity;
        }

        @Override
        public AuroraTokens.BrandSpec brand() {
            return new AuroraTokens.BrandSpec(
                APP_NAME,
                AuroraI18n.localize("Tinder Mod & Auto-Swipe Controls", "\u0110i\u1ec1u khi\u1ec3n Tinder Mod & Auto-Swipe"),
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(activity),
                0xfffe3c72,
                0xffff655b,
                0xffedba00,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{"Aurora v7.0", "KazeXor Patches (GPL-3.0)"}
            );
        }

        @Override
        public List<AuroraControlHub.Section> sections() {
            List<AuroraControlHub.Section> result = new ArrayList<>();
            for (SectionDef sec : SectionDef.values()) {
                List<AuroraControlHub.Feature> features = new ArrayList<>();
                for (FeatureItem item : FeatureItem.values()) {
                    if (item.section == sec) {
                        features.add(new AuroraControlHub.Feature("td_" + item.id, item.title(), item.detail(), item));
                    }
                }
                result.add(new AuroraControlHub.Section(sec.id, sec.title(), features));
            }
            return result;
        }

        private static FeatureItem of(AuroraControlHub.Feature feature) {
            return (FeatureItem) feature.tag();
        }

        @Override
        public boolean isEnabled(AuroraControlHub.Feature feature) {
            FeatureItem item = of(feature);
            if (item == FeatureItem.AUTO_SWIPE) {
                return !paused && TinderAutoSwipeHooks.isRunning();
            }
            if (item == FeatureItem.AUTO_UNMATCH) {
                return !paused && TinderAutoUnmatchHooks.isRunning();
            }
            return active(item.bit);
        }

        @Override
        public boolean setEnabled(AuroraControlHub.Feature feature, boolean on, Runnable rebuild) {
            FeatureItem item = of(feature);
            if (item == FeatureItem.AUTO_SWIPE) {
                if (paused) {
                    return false;
                }
                TinderAutoSwipeHooks.setRunning(on);
                return true;
            }
            if (item == FeatureItem.AUTO_UNMATCH) {
                if (paused || !on) {
                    return false;
                }
                TinderAutoUnmatchHooks.runAutoUnmatch(activity, TinderAutoUnmatchHooks.getStaleDays());
                return true;
            }
            if (paused && item.bit != BIT_PILL) {
                return false;
            }
            enabledMask = on ? (enabledMask | item.bit) : (enabledMask & ~item.bit);
            if (prefs != null) {
                prefs.edit().putInt(KEY_MASK, enabledMask).apply();
            }
            if (item.bit == BIT_PILL) {
                syncPill(activity);
            }
            return true;
        }

        @Override
        public boolean matches(AuroraControlHub.Feature feature, String query) {
            if (query == null || query.trim().isEmpty()) {
                return true;
            }
            String q = query.toLowerCase(Locale.ROOT);
            FeatureItem item = of(feature);
            return item.title().toLowerCase(Locale.ROOT).contains(q)
                || item.detail().toLowerCase(Locale.ROOT).contains(q);
        }

        @Override
        public boolean isPaused() {
            return paused;
        }

        @Override
        public void setPaused(boolean value, Runnable rebuild) {
            paused = value;
            if (value) {
                TinderAutoSwipeHooks.setRunning(false);
            }
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_PAUSED, value).apply();
            }
        }

        @Override
        public void setAllEnabled(boolean on) {
            if (paused) {
                return;
            }
            int modBits = DEFAULT_MASK & ~BIT_PILL;
            enabledMask = on ? (enabledMask | modBits) : (enabledMask & ~modBits);
            if (prefs != null) {
                prefs.edit().putInt(KEY_MASK, enabledMask).apply();
            }
        }

        @Override
        public View details(AuroraControlHub.Feature feature, AuroraTokens.AuroraPalette p, Runnable rebuild) {
            FeatureItem item = of(feature);
            int pad = Math.round(12 * activity.getResources().getDisplayMetrics().density);
            if (item == FeatureItem.AUTO_SWIPE) {
                return speedControl(activity, pad);
            }
            if (item == FeatureItem.AUTO_UNMATCH) {
                return staleDaysControl(activity, pad);
            }
            return null;
        }

        @Override
        public void registerIntegrations() {
            AuroraSafeMode.registerAppHandler(APP_NAME, (context, safe) -> setPaused(safe, null));
            AuroraProfileBackup.registerAppAdapter(APP_NAME, AuroraProfileBackup.sharedPrefsAdapter(PREFS_NAME));
        }
    }

    @Override
    public void onActivityResumed(final Activity a) {
        try {
            pendingShortcut |= AuroraExclusiveSettingsEntry.consumeOpenHubIntent(a);
            if (a.isFinishing() || a.isDestroyed()) {
                return;
            }
            syncPill(a);
            if (a.getClass().getName().equals("com.tinder.settings.activity.SettingsActivity")) {
                AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    a,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                        "Tinder X0R",
                        AuroraI18n.localize("Auto-Swipe & Mod Hub", "Auto-Swipe & C\u00e0i \u0111\u1eb7t Mod"),
                        "X0R",
                        0xfffe3c72,
                        0xffff655b,
                        false,
                        () -> show(a)
                    )
                );
            }
            if (!shortcutRequested) {
                AuroraExclusiveSettingsEntry.ensureLauncherShortcut(a, "tinder_x0r", "Tinder X0R", "Tinder X0R", null);
                shortcutRequested = true;
            }
            if (pendingShortcut) {
                a.getWindow().getDecorView().post(() -> {
                    if (pendingShortcut && !a.isFinishing() && !a.isDestroyed()) {
                        pendingShortcut = false;
                        show(a);
                    }
                });
            }
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "onActivityResumed error", error);
        }
    }

    @Override
    public void onActivityCreated(Activity a, Bundle state) {
        try {
            pendingShortcut |= AuroraExclusiveSettingsEntry.consumeOpenHubIntent(a);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "onActivityCreated error", error);
        }
    }

    @Override
    public void onActivityDestroyed(Activity a) {
        try {
            AuroraExclusiveSettingsEntry.detachFromActivity(a);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "onActivityDestroyed error", error);
        }
    }

    @Override
    public void onActivityStarted(Activity a) {}

    @Override
    public void onActivityPaused(Activity a) {}

    @Override
    public void onActivityStopped(Activity a) {}

    @Override
    public void onActivitySaveInstanceState(Activity a, Bundle out) {}
}
