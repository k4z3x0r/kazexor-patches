/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.messenger;

import android.content.Intent;
import android.net.Uri;

import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Independent Daily Commerce &amp; Affiliate Ad Shield for Messenger X0R.
 *
 * <p>Blocks unsolicited daily e-commerce / affiliate interstitials, WebView ad popups,
 * sponsored commerce rows, and forced external shopping redirects (Shopee, Lazada,
 * TikTok Shop, Temu, Shein, and affiliate shorteners) while preserving normal user-shared
 * links and conversations. 100% original implementation, zero external dependencies,
 * Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerCommerceAdShield {
    private static final AtomicInteger BLOCKED_COUNT = new AtomicInteger(0);
    private static final AtomicReference<String> LAST_BLOCKED = new AtomicReference<>("");

    private static final Set<String> COMMERCE_AD_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "shp.ee",
            "shope.ee",
            "s.shopee.vn",
            "s.shopee.co.id",
            "s.shopee.co.th",
            "s.shopee.ph",
            "s.shopee.com.my",
            "s.lazada.vn",
            "c.lazada.vn",
            "pages.lazada.vn",
            "click.accesstrade.vn",
            "go.isclix.com",
            "atplink.com",
            "go.ecomobi.com",
            "ti.ki",
            "shorten.asia",
            "shopeecdn.com"
    )));

    private static final Set<String> COMMERCE_PACKAGES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "com.shopee.vn",
            "com.shopee.id",
            "com.shopee.th",
            "com.shopee.ph",
            "com.shopee.my",
            "com.shopee.sg",
            "com.lazada.android",
            "vn.tiki.app.tikiandroid",
            "com.einnovation.temu",
            "com.zzkko"
    )));

    private static final String[] COMMERCE_AD_SCHEMES = {
            "shopee://",
            "lazada://",
            "tiki://",
            "temu://",
            "shein://"
    };

    private static final String[] DAILY_AD_KEYWORDS = {
            "daily shopee ad",
            "shopee ad",
            "săn deal",
            "flash sale",
            "siêu sale",
            "voucher shopee",
            "nhận xu shopee",
            "lazada flash",
            "tiktok shop deal",
            "sponsored ad",
            "quảng cáo mỗi ngày"
    };

    private MessengerCommerceAdShield() {
    }

    public static boolean isEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_DAILY_COMMERCE_AD_SHIELD);
    }

    public static int getBlockedCount() {
        return BLOCKED_COUNT.get();
    }

    public static String getLastBlockedSummary() {
        return LAST_BLOCKED.get();
    }

    public static void resetStats() {
        BLOCKED_COUNT.set(0);
        LAST_BLOCKED.set("");
    }

    /**
     * Checks whether a URL is a known commerce ad, affiliate redirect, or forced shopping deep link.
     */
    public static boolean isCommerceAdUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        String trimmed = rawUrl.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);

        for (String scheme : COMMERCE_AD_SCHEMES) {
            if (lower.startsWith(scheme)) {
                return true;
            }
        }

        if (lower.startsWith("intent://")) {
            for (String pkg : COMMERCE_PACKAGES) {
                if (lower.contains("package=" + pkg)) {
                    return true;
                }
            }
        }

        String host = extractHost(trimmed);
        if (host.isEmpty()) return false;

        if (COMMERCE_AD_HOSTS.contains(host)) {
            return true;
        }
        for (String adHost : COMMERCE_AD_HOSTS) {
            if (host.endsWith("." + adHost)) {
                return true;
            }
        }

        if (host.endsWith("shopee.vn") || host.endsWith("shopee.com")) {
            return lower.contains("/universal-link")
                    || lower.contains("af_siteid=")
                    || lower.contains("utm_campaign=")
                    || lower.contains("mmp_pid=")
                    || lower.contains("smtt=");
        }
        if (host.endsWith("lazada.vn")) {
            return lower.contains("exlaz=") || lower.contains("laz_trackid=") || lower.contains("spm=");
        }
        return false;
    }

    /**
     * Evaluates an outgoing or auto-triggered Android Intent (e.g., daily ad popup redirect).
     */
    public static boolean shouldBlockAutoPopupIntent(Intent intent) {
        if (intent == null) return false;
        Uri data = intent.getData();
        return shouldBlockAutoPopupTarget(intent.getPackage(), data != null ? data.toString() : null);
    }

    /**
     * Evaluates a target package name and/or URI string for unsolicited commerce redirects.
     */
    public static boolean shouldBlockAutoPopupTarget(String packageName, String url) {
        if (!isEnabled()) return false;

        if (packageName != null && COMMERCE_PACKAGES.contains(packageName.toLowerCase(Locale.ROOT))) {
            recordBlocked("intent-pkg", packageName);
            return true;
        }

        if (url != null && isCommerceAdUrl(url)) {
            recordBlocked("intent-uri", url);
            return true;
        }
        return false;
    }

    /**
     * Evaluates a popup dialog / banner payload (such as daily Shopee ad dialogs).
     */
    public static boolean shouldBlockCommercePopupDialog(
            CharSequence title,
            CharSequence message,
            String actionUrl,
            boolean isSponsoredOrAutoPopup
    ) {
        if (!isEnabled()) return false;
        if (isCommerceAdUrl(actionUrl)) {
            recordBlocked("popup-url", actionUrl);
            return true;
        }
        if (!isSponsoredOrAutoPopup) {
            return false;
        }
        String combined = ((title != null ? title.toString() : "") + " " +
                (message != null ? message.toString() : "")).toLowerCase(Locale.ROOT);
        for (String kw : DAILY_AD_KEYWORDS) {
            if (combined.contains(kw)) {
                recordBlocked("popup-keyword", kw);
                return true;
            }
        }
        return false;
    }

    /**
     * Evaluates an inbox thread/card candidate when sponsored or commerce ad flags are present.
     */
    public static boolean shouldBlockThreadAd(
            String title,
            String snippet,
            String url,
            boolean isSponsored
    ) {
        if (!isEnabled()) return false;
        if (isSponsored && isCommerceAdUrl(url)) {
            recordBlocked("thread-url", url);
            return true;
        }
        if (!isSponsored) return false;
        String combined = ((title != null ? title : "") + " " +
                (snippet != null ? snippet : "")).toLowerCase(Locale.ROOT);
        for (String kw : DAILY_AD_KEYWORDS) {
            if (combined.contains(kw)) {
                recordBlocked("thread-keyword", kw);
                return true;
            }
        }
        return false;
    }

    /**
     * Lightweight reflection-safe check on an arbitrary inbox ThreadSummary / row object.
     */
    public static boolean isSponsoredCommerceRow(Object summary) {
        if (summary == null || !isEnabled()) return false;
        String desc = summary.toString();
        if (desc == null || desc.isEmpty()) return false;
        String lower = desc.toLowerCase(Locale.ROOT);
        boolean looksSponsored = lower.contains("adcontext") || lower.contains("sponsored") || lower.contains("promo");
        if (!looksSponsored) return false;
        for (String kw : DAILY_AD_KEYWORDS) {
            if (lower.contains(kw)) {
                recordBlocked("summary-row", kw);
                return true;
            }
        }
        return false;
    }

    private static void recordBlocked(String reason, String target) {
        BLOCKED_COUNT.incrementAndGet();
        String safeTarget = target == null ? "" : (target.length() > 96 ? target.substring(0, 96) : target);
        LAST_BLOCKED.set(reason + ":" + safeTarget);
        MessengerLogger.i("CommerceAdShield blocked [" + reason + "]: " + safeTarget);
    }

    private static String extractHost(String rawUrl) {
        try {
            URI uri = URI.create(rawUrl);
            String host = uri.getHost();
            if (host != null && !host.isEmpty()) {
                return host.toLowerCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }
        return "";
    }
}
