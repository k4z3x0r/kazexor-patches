/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Community / Waze-format Alerts parser,
 * Flock/ALPR camera corridor avoidance router, and offline map expiry guard.
 */
public final class MapsCommunityAlertsAndOfflineEngine {

    public static final class CommunityAlert {
        public final String type;
        public final String subtype;
        public final double lat;
        public final double lon;
        public final int reliability;

        public CommunityAlert(String type, String subtype, double lat, double lon, int reliability) {
            this.type = type;
            this.subtype = subtype;
            this.lat = lat;
            this.lon = lon;
            this.reliability = reliability;
        }
    }

    private static volatile long lastWazeFetchMs = 0L;
    private static volatile List<CommunityAlert> cachedWazeAlerts = new ArrayList<CommunityAlert>();

    public interface LiveAlertsCallback {
        void onAlertsLoaded(List<CommunityAlert> alerts);
    }

    private MapsCommunityAlertsAndOfflineEngine() {}

    /**
     * Fetches live community/Waze-format GeoRSS alerts around (lat, lon) with a 60s rate limit.
     */
    public static void fetchLiveWazeAlertsAsync(
            final double lat, final double lon, final double radiusDeg, final LiveAlertsCallback cb) {
        if (!ZaxorMapsPrefs.communityAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) return;
        long now = System.currentTimeMillis();
        if (now - lastWazeFetchMs < 60_000L && !cachedWazeAlerts.isEmpty()) {
            if (cb != null) cb.onAlertsLoaded(cachedWazeAlerts);
            return;
        }
        lastWazeFetchMs = now;
        new Thread(new Runnable() {
            @Override
            public void run() {
                java.net.HttpURLConnection conn = null;
                try {
                    String urlStr = String.format(Locale.US,
                            "https://www.waze.com/live-map/api/georss?top=%.5f&bottom=%.5f&left=%.5f&right=%.5f&env=row&types=alerts,traffic",
                            lat + radiusDeg, lat - radiusDeg, lon - radiusDeg, lon + radiusDeg);
                    conn = (java.net.HttpURLConnection) new java.net.URL(urlStr).openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    if (conn.getResponseCode() == 200) {
                        java.io.BufferedReader br = new java.io.BufferedReader(
                                new java.io.InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        br.close();
                        List<CommunityAlert> parsed = parseAlertsJson(sb.toString());
                        cachedWazeAlerts = parsed;
                        ZaxorMapsPrefs.recordHit("community.waze_live_fetched");
                        if (cb != null) cb.onAlertsLoaded(parsed);
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }, "zaxor-waze-feed").start();
    }

    /**
     * Parses community/Waze-compatible GeoJSON or JSON alert arrays (POLICE, HAZARD, JAM, FLOCK_ALPR).
     */
    public static List<CommunityAlert> parseAlertsJson(String rawJson) {
        List<CommunityAlert> out = new ArrayList<CommunityAlert>();
        if (rawJson == null || rawJson.trim().isEmpty()) return out;
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONArray alerts = root.optJSONArray("alerts");
            if (alerts == null) alerts = root.optJSONArray("features");
            if (alerts == null) return out;

            for (int i = 0; i < alerts.length(); i++) {
                JSONObject item = alerts.optJSONObject(i);
                if (item == null) continue;
                String type = item.optString("type", "HAZARD").toUpperCase(Locale.ROOT);
                String subtype = item.optString("subtype", "");
                int rel = item.optInt("reliability", 5);
                double lat = Double.NaN;
                double lon = Double.NaN;

                JSONObject loc = item.optJSONObject("location");
                if (loc != null) {
                    lat = loc.optDouble("y", loc.optDouble("lat", Double.NaN));
                    lon = loc.optDouble("x", loc.optDouble("lon", Double.NaN));
                } else if (item.has("lat") && item.has("lon")) {
                    lat = item.optDouble("lat", Double.NaN);
                    lon = item.optDouble("lon", Double.NaN);
                }
                if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
                    out.add(new CommunityAlert(type, subtype, lat, lon, rel));
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    /**
     * Checks whether any ALPR / Flock camera node sits within {@code corridorMeters} of the direct segment
     * between start and destination, and generates a perpendicular detour waypoint to route around it.
     */
    public static double[] computeAvoidanceDetour(
            double startLat, double startLon,
            double endLat, double endLon,
            List<CommunityAlert> cameras,
            double corridorMeters) {
        if (cameras == null || cameras.isEmpty()) return null;
        double midLat = (startLat + endLat) * 0.5;
        double midLon = (startLon + endLon) * 0.5;
        CommunityAlert blocking = null;
        double bestDist = Double.MAX_VALUE;

        for (CommunityAlert cam : cameras) {
            if (!cam.type.contains("FLOCK") && !cam.type.contains("ALPR") && !cam.type.contains("CAMERA")) {
                continue;
            }
            double d = haversineMeters(midLat, midLon, cam.lat, cam.lon);
            if (d <= corridorMeters && d < bestDist) {
                bestDist = d;
                blocking = cam;
            }
        }
        if (blocking == null) return null;

        // Offset perpendicular to start->end vector by ~1.2x corridorMeters.
        double dx = endLon - startLon;
        double dy = endLat - startLat;
        double norm = Math.hypot(dx, dy);
        if (norm < 1e-6) return null;
        double perpLat = -dx / norm;
        double perpLon = dy / norm;
        double degOffset = (corridorMeters * 1.25) / 111320.0;
        return new double[]{
                blocking.lat + perpLat * degOffset,
                blocking.lon + perpLon * degOffset
        };
    }

    public static String buildDetourNavigationUrl(
            double startLat, double startLon,
            double endLat, double endLon,
            List<CommunityAlert> cameras,
            double corridorMeters) {
        double[] detour = computeAvoidanceDetour(startLat, startLon, endLat, endLon, cameras, corridorMeters);
        StringBuilder sb = new StringBuilder("https://www.google.com/maps/dir/?api=1");
        sb.append("&origin=").append(String.format(Locale.US, "%.6f,%.6f", startLat, startLon));
        sb.append("&destination=").append(String.format(Locale.US, "%.6f,%.6f", endLat, endLon));
        if (detour != null) {
            sb.append("&waypoints=").append(String.format(Locale.US, "%.6f,%.6f", detour[0], detour[1]));
        }
        sb.append("&travelmode=driving");
        return sb.toString();
    }

    public static void launchDetourRoute(Context ctx, String url) {
        if (ctx == null || url == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(ctx.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
            ZaxorMapsPrefs.recordHit("flock.detour_launched");
        } catch (Throwable ignored) {}
    }

    /**
     * Refreshes local offline cache file modification timestamps so Maps does not prematurely purge
     * downloaded regional map tiles when Better Offline Maps Guard is enabled.
     */
    public static int refreshOfflineCacheTimestamps(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.offlineMapGuardPatched() || !ZaxorMapsPrefs.BETTER_OFFLINE_MAPS) {
            return 0;
        }
        int touched = 0;
        long now = System.currentTimeMillis();
        try {
            File[] roots = new File[]{ctx.getFilesDir(), ctx.getCacheDir(), ctx.getExternalFilesDir(null)};
            for (File r : roots) {
                if (r == null || !r.isDirectory()) continue;
                File[] children = r.listFiles();
                if (children == null) continue;
                for (File child : children) {
                    String n = child.getName().toLowerCase(Locale.ROOT);
                    if (n.contains("offline") || n.contains("rasta") || n.contains("tile")) {
                        if (child.setLastModified(now)) touched++;
                    }
                }
            }
            if (touched > 0) ZaxorMapsPrefs.recordHit("offline.guard_touched");
        } catch (Throwable ignored) {}
        return touched;
    }

    public static double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        float[] res = new float[1];
        try {
            Location.distanceBetween(lat1, lon1, lat2, lon2, res);
            return res[0];
        } catch (Throwable t) {
            double r = 6371000.0;
            double dLat = Math.toRadians(lat2 - lat1);
            double dLon = Math.toRadians(lon2 - lon1);
            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                    * Math.sin(dLon / 2) * Math.sin(dLon / 2);
            return 2.0 * r * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        }
    }
}
