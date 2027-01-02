// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.tinder;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Captures Tinder session headers from Request.Builder and unmatches stale non-repliers on demand.
 */
public final class TinderAutoUnmatchHooks {
    private static final String TAG = "tinder.x0r.unmatch";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static final ConcurrentHashMap<String, String> HEADERS = new ConcurrentHashMap<>();
    private static volatile int sStaleDays = 3;

    private TinderAutoUnmatchHooks() {
    }

    public static int getStaleDays() {
        return sStaleDays;
    }

    public static void setStaleDays(int days) {
        sStaleDays = Math.max(1, Math.min(days, 30));
    }

    public static boolean isRunning() {
        return RUNNING.get();
    }

    public static void captureHeader(String name, String value) {
        if (name == null || value == null || value.isEmpty()) {
            return;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.equals("x-auth-token")
            || lower.equals("user-agent")
            || lower.equals("app-version")
            || lower.equals("tinder-version")
            || lower.equals("platform")
            || lower.equals("os-version")) {
            HEADERS.put(name, value);
        }
    }

    public static void runAutoUnmatch(final Context context, final int staleDays) {
        if (context == null) {
            return;
        }
        final Context appCtx = context.getApplicationContext();
        String token = findAuthToken();
        if (token == null || token.isEmpty()) {
            toast(appCtx, "Open Tinder matches/feed first to capture auth token");
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            toast(appCtx, "Auto-Unmatch already running...");
            return;
        }
        final int days = Math.max(1, Math.min(staleDays, 30));
        toast(appCtx, "Scanning stale non-repliers (>" + days + "d)...");
        EXECUTOR.execute(() -> {
            int unmatched = 0;
            int scanned = 0;
            try {
                long cutoffMs = System.currentTimeMillis() - (days * 86400_000L);
                String pageToken = null;
                for (int page = 0; page < 5; page++) {
                    StringBuilder url = new StringBuilder("https://api.gotinder.com/v2/matches?count=60&message=1");
                    if (pageToken != null && !pageToken.isEmpty()) {
                        url.append("&page_token=").append(URLEncoder.encode(pageToken, "UTF-8"));
                    }
                    String body = request("GET", url.toString());
                    if (body == null) {
                        break;
                    }
                    JSONObject root = new JSONObject(body);
                    JSONObject data = root.optJSONObject("data");
                    if (data == null) {
                        break;
                    }
                    JSONArray matches = data.optJSONArray("matches");
                    if (matches == null || matches.length() == 0) {
                        break;
                    }
                    for (int i = 0; i < matches.length(); i++) {
                        JSONObject match = matches.optJSONObject(i);
                        if (match == null) {
                            continue;
                        }
                        scanned++;
                        if (isStaleNonReplier(match, cutoffMs)) {
                            String matchId = match.optString("_id", match.optString("id", ""));
                            if (!matchId.isEmpty() && deleteMatch(matchId)) {
                                unmatched++;
                                Thread.sleep(550L);
                            }
                        }
                    }
                    pageToken = data.optString("next_page_token", "");
                    if (pageToken.isEmpty()) {
                        break;
                    }
                }
                toast(appCtx, "Auto-Unmatch done: " + unmatched + "/" + scanned + " removed (>" + days + "d)");
            } catch (Exception e) {
                Log.w(TAG, "Auto-Unmatch error", e);
                toast(appCtx, "Auto-Unmatch error: " + e.getMessage());
            } finally {
                RUNNING.set(false);
            }
        });
    }

    private static boolean isStaleNonReplier(JSONObject match, long cutoffMs) {
        JSONArray messages = match.optJSONArray("messages");
        if (messages == null || messages.length() == 0) {
            return false;
        }
        JSONObject person = match.optJSONObject("person");
        String theirId = person != null ? person.optString("_id", "") : "";
        if (theirId.isEmpty()) {
            return false;
        }
        JSONObject lastMsg = messages.optJSONObject(messages.length() - 1);
        if (lastMsg == null) {
            return false;
        }
        String fromId = lastMsg.optString("from", "");
        if (fromId.isEmpty() || fromId.equals(theirId)) {
            return false;
        }
        String dateStr = lastMsg.optString("sent_date", match.optString("last_activity_date", ""));
        long ts = parseIsoUtc(dateStr);
        return ts > 0L && ts < cutoffMs;
    }

    private static long parseIsoUtc(String iso) {
        if (iso == null || iso.isEmpty()) {
            return 0L;
        }
        String[] patterns = {
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        };
        for (String p : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(p, Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                return sdf.parse(iso).getTime();
            } catch (Exception ignored) {
            }
        }
        return 0L;
    }

    private static String findAuthToken() {
        for (Map.Entry<String, String> e : HEADERS.entrySet()) {
            if (e.getKey().equalsIgnoreCase("x-auth-token")) {
                return e.getValue();
            }
        }
        return null;
    }

    private static boolean deleteMatch(String matchId) {
        try {
            String url = "https://api.gotinder.com/user/matches/" + URLEncoder.encode(matchId, "UTF-8");
            HttpURLConnection conn = open("DELETE", url);
            int code = conn.getResponseCode();
            conn.disconnect();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            Log.w(TAG, "deleteMatch failed for " + matchId, e);
            return false;
        }
    }

    private static String request(String method, String urlStr) throws Exception {
        HttpURLConnection conn = open(method, urlStr);
        try {
            int code = conn.getResponseCode();
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            if (is == null || code < 200 || code >= 300) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private static HttpURLConnection open(String method, String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("Accept", "application/json");
        for (Map.Entry<String, String> e : HEADERS.entrySet()) {
            conn.setRequestProperty(e.getKey(), e.getValue());
        }
        return conn;
    }

    private static void toast(final Context ctx, final String msg) {
        MAIN_HANDLER.post(() -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show());
    }
}
