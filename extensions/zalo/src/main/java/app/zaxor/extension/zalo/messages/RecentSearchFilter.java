/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.passcode.ZaloHiddenChatShield;
import app.zaxor.extension.zalo.settings.Wave901;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/** Filters only the transient recent-search lists. Never writes to the history store. */
public final class RecentSearchFilter {
    private RecentSearchFilter() { }

    public static String profileUidField() { return ""; }
    public static List<?> contacts(List<?> rows) { return filter(rows, false); }
    public static List<?> accounts(List<?> rows) { return filter(rows, true); }

    private static List<?> filter(List<?> rows, boolean accounts) {
        if (rows == null || rows.isEmpty()) return rows;
        boolean shield = false;
        try {
            Context context = ZaloEnv.appContext(Patch.CORE);
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return rows;
            shield = Wave901.installed("hidden-chat-shield") && ZaloHiddenChatShield.isEnabled(context);
            boolean oa = accounts && Wave901.installed("hide-oa-accounts-in-messages");
            if (!shield && !oa) return rows;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            String account = ZaloEnv.currentAccount(Patch.CORE);
            String suffix = account == null ? "" : account;
            boolean hideAll = oa && OfficialAccounts.isOAMessagesHidden(context);
            Set<String> blocked = oa ? prefs.getStringSet(ZaxorPrefs.OA_BLOCKED_UIDS + suffix, Collections.emptySet()) : Collections.emptySet();
            Set<String> allowed = hideAll ? prefs.getStringSet(ZaxorPrefs.OA_ALLOWLIST_UIDS + suffix, Collections.emptySet()) : Collections.emptySet();
            if (!active(shield, hideAll, blocked)) return rows;
            Map<String, ?> snapshot = shield ? prefs.getAll() : Collections.emptyMap();
            boolean keywords = hideAll && OfficialAccounts.isAllowlistModeEnabled(context);
            boolean presets = keywords && OfficialAccounts.isAllowlistVnBanksEnabled(context);
            List<String> custom = keywords ? OfficialAccounts.parseKeywords(prefs.getString(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS, "")) : Collections.emptyList();
            ProfileReader reader = new ProfileReader();
            return select(rows, shield, hideAll, (row, uid) -> oa && OfficialAccounts.shouldSuppressOaDecision(
                hideAll, keywords, presets, uid, keywords ? reader.title(row) : null, allowed, blocked, custom),
                uid -> BiometricLock.isConvLockedInPrefsMap(snapshot, account, account, uid), reader);
        } catch (RuntimeException | LinkageError unavailable) {
            return shield ? Collections.emptyList() : rows;
        }
    }

    static boolean active(boolean shield, boolean hideAll, Set<String> blocked) {
        return shield || hideAll || !blocked.isEmpty();
    }

    static <T> List<T> select(List<T> rows, boolean shield, boolean hideAll, BiPredicate<Object, String> suppress,
            Predicate<String> locked, Function<Object, String> reader) {
        List<T> visible = new ArrayList<>(rows.size());
        for (T row : rows) {
            String uid = reader.apply(row);
            if (uid == null || uid.isEmpty()) {
                if (!shield && !hideAll) visible.add(row);
            } else if (!(shield && locked.test(uid)) && !suppress.test(row, uid)) {
                visible.add(row);
            }
        }
        return visible.size() == rows.size() ? rows : visible;
    }

    // Resolve once per list, never cache a row, profile or account across searches.
    private static final class ProfileReader implements Function<Object, String> {
        private Field profile;
        private Field uid;
        private Field label;

        String title(Object row) {
            try {
                Object text = label == null ? null : label.get(row);
                return text == null ? null : text.toString();
            } catch (IllegalAccessException | RuntimeException unavailable) {
                return null;
            }
        }

        @Override public String apply(Object row) {
            if (row == null) return null;
            try {
                if (profile == null) {
                    Field match = null;
                    for (Field candidate : row.getClass().getDeclaredFields()) {
                        if (Modifier.isStatic(candidate.getModifiers())) continue;
                        if (candidate.getType() == CharSequence.class) {
                            candidate.setAccessible(true);
                            label = candidate;
                        }
                        if (!candidate.getType().getName().equals("com.zing.zalo.control.ContactProfile")) continue;
                        if (match != null) return null;
                        match = candidate;
                    }
                    if (match == null) return null;
                    match.setAccessible(true);
                    uid = ZaloReflectCache.findField(match.getType(), profileUidField());
                    profile = match;
                }
                Object value = profile.get(row);
                return value == null || uid == null ? null : (String) uid.get(value);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                return null;
            }
        }
    }
}
