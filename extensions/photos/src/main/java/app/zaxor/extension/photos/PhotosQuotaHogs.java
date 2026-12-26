/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Read-only list of cloud items that count against account storage, largest first.

package app.zaxor.extension.photos;

import android.app.Activity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class PhotosQuotaHogs {

    private static final int NAMES_SHOWN = 50;

    static final class Item {
        final String name;
        final long bytes;
        final boolean video;

        Item(String name, long bytes, boolean video) {
            this.name = name;
            this.bytes = bytes;
            this.video = video;
        }
    }

    private PhotosQuotaHogs() {
    }

    /** Null when this Photos library does not record what each item costs. */
    static String listSql(Set<String> columns) {
        if (!columns.contains("quota_charged_bytes")) return null;
        String name = columns.contains("filename") ? "MAX(filename)" : "NULL";
        StringBuilder sql = new StringBuilder("SELECT ").append(name)
                .append(", MAX(quota_charged_bytes), MAX(type), MAX(capture_timestamp) FROM remote_media ")
                .append("WHERE quota_charged_bytes > 0");
        if (columns.contains("state")) sql.append(" AND state = 0");
        if (columns.contains("trash_timestamp")) sql.append(" AND IFNULL(trash_timestamp, 0) = 0");
        return sql.append(" GROUP BY dedup_key ORDER BY MAX(quota_charged_bytes) DESC").toString();
    }

    static String formatReport(List<Item> items, boolean vi, int shown) {
        if (items.isEmpty()) {
            return vi ? "Không có mục đã đồng bộ nào đang chiếm dung lượng. Nếu thư viện vẫn đang đồng bộ, hãy xem lại sau."
                    : "No synced item counts against your storage. If the library is still syncing, check again later.";
        }
        long total = 0, videoBytes = 0;
        int videos = 0;
        for (Item item : items) {
            total += item.bytes;
            if (item.video) {
                videos++;
                videoBytes += item.bytes;
            }
        }
        StringBuilder out = new StringBuilder()
                .append(items.size()).append(vi ? " mục đang chiếm " : " items count against your storage: ")
                .append(PhotosStorageHygieneEngine.formatBytes(total))
                .append(vi ? "\n• Video: " : "\n• Videos: ").append(videos)
                .append(" (").append(PhotosStorageHygieneEngine.formatBytes(videoBytes)).append(")")
                .append(vi ? "\n• Ảnh: " : "\n• Photos: ").append(items.size() - videos)
                .append(" (").append(PhotosStorageHygieneEngine.formatBytes(total - videoBytes)).append(")")
                .append(vi ? "\n\nNặng nhất:" : "\n\nLargest:");
        for (int i = 0; i < Math.min(shown, items.size()); i++) {
            Item item = items.get(i);
            out.append("\n• ").append(PhotosStorageHygieneEngine.formatBytes(item.bytes))
                    .append(" — ").append(item.name);
        }
        if (items.size() > shown) {
            out.append("\n+").append(items.size() - shown).append(vi ? " mục nữa" : " more");
        }
        return out.toString();
    }

    /** Null means the library could not answer. */
    private static List<Item> scan(File file) {
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(
                file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY)) {
            Set<String> columns = new HashSet<>();
            try (Cursor c = db.rawQuery("PRAGMA table_info(remote_media)", null)) {
                while (c.moveToNext()) columns.add(c.getString(1));
            }
            String sql = listSql(columns);
            if (sql == null) return null;
            SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            List<Item> items = new ArrayList<>();
            try (Cursor c = db.rawQuery(sql, null)) {
                while (c.moveToNext()) {
                    String name = c.getString(0);
                    if (name == null || name.isEmpty()) name = date.format(new Date(c.getLong(3)));
                    // remote_media.type: 1 photo, 2 video.
                    items.add(new Item(name, c.getLong(1), c.getInt(2) == 2));
                }
            }
            return items;
        } catch (Throwable e) {
            PhotosLogger.warn("Quota Hogs scan failed", e);
            return null;
        }
    }

    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new Thread(() -> {
            File file = PhotosBackupHealthMonitor.findActiveGPhotosDb(activity);
            List<Item> items = file == null ? null : scan(file);
            activity.runOnUiThread(() -> show(activity, items));
        }).start();
    }

    private static void show(Activity activity, List<Item> items) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null) {
            Toast.makeText(activity, PhotosI18n.t("Could not read the Photos library",
                    "Không đọc được thư viện Photos"), Toast.LENGTH_LONG).show();
            return;
        }
        PhotosHooks.recordHit("quota_hogs_scan");
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Quota Hogs", "Ngốn dung lượng"),
                PhotosI18n.t("Cloud items that use your Google storage", "Mục trên cloud đang dùng dung lượng Google"),
                formatReport(items, PhotosI18n.isVietnamese(), NAMES_SHOWN), false,
                null, null, null, null, null, null);
    }
}
