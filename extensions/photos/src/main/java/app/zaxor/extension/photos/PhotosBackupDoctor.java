/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// Lists local media that has no cloud copy, why, and resets failed uploads so Photos tries them again.

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PhotosBackupDoctor {

    // Values Google Photos persists in backup_item_status.state (read from the 8.4 upload state enum).
    private static final int STATE_FINISHED = 1;
    private static final int STATE_FAILED = 3;

    private static final int NAMES_PER_REASON = 15;

    static final String RETRY_SQL = "UPDATE backup_item_status SET state = 2, permanent_failure_reason = 0, "
            + "upload_attempt_count = 0, next_attempt_timestamp = 0 "
            + "WHERE dedup_key = ? AND (state = 3 OR permanent_failure_reason > 0)";

    enum Reason {
        FAILED("Upload failed", "Tải lên thất bại"),
        RETRYING("Temporary error, Photos is retrying", "Lỗi tạm, Photos đang thử lại"),
        WAITING("Waiting to upload", "Đang chờ tải lên"),
        NOT_QUEUED("Not queued yet", "Chưa vào hàng đợi"),
        FOLDER_OFF("Folder backup is off", "Thư mục đang tắt sao lưu");

        final String en;
        final String vi;

        Reason(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    static final class Item {
        final String dedupKey;
        final String name;
        final Reason reason;
        final int failureCode;

        Item(String dedupKey, String name, Reason reason, int failureCode) {
            this.dedupKey = dedupKey;
            this.name = name;
            this.reason = reason;
            this.failureCode = failureCode;
        }
    }

    private PhotosBackupDoctor() {
    }

    /** Null means Photos already finished this upload. {@code state} is null when there is no status row. */
    static Reason classify(Integer state, int failureCode, int attempts, boolean folderBackedUp) {
        if (state != null && state == STATE_FINISHED) return null;
        if (failureCode > 0 || (state != null && state == STATE_FAILED)) return Reason.FAILED;
        if (!folderBackedUp) return Reason.FOLDER_OFF;
        if (state == null) return Reason.NOT_QUEUED;
        return attempts > 0 ? Reason.RETRYING : Reason.WAITING;
    }

    static String failureText(int code, boolean vi) {
        switch (code) {
            case 3: return vi ? "Loại nội dung không hợp lệ" : "Invalid content type";
            case 4:
            case 5: return vi ? "Định dạng không được hỗ trợ" : "Format not supported";
            case 6: return vi ? "Tệp quá lớn" : "File too large";
            case 7: return vi ? "Độ phân giải quá cao" : "Resolution too high";
            case 8: return vi ? "Tệp hoặc độ phân giải quá lớn" : "File size or resolution too large";
            default: return (vi ? "Tải lên thất bại (mã " : "Upload failed (code ") + code + ")";
        }
    }

    static String listSql(Set<String> local) {
        boolean folder = local.contains("bucket_id") && local.contains("in_camera_folder");
        String name = local.contains("folder_name") ? "l.folder_name" : "NULL";
        String backed = folder
                ? "(l.in_camera_folder = 1 OR l.bucket_id IN (SELECT bucket_id FROM backup_folders))"
                : "1";
        StringBuilder sql = new StringBuilder("SELECT l.dedup_key, l.content_uri, ").append(name)
                .append(", MAX(").append(backed).append("), MAX(b.state), ")
                .append("MAX(b.permanent_failure_reason), MAX(b.upload_attempt_count) ")
                .append("FROM local_media l LEFT JOIN backup_item_status b ON b.dedup_key = l.dedup_key ")
                .append("WHERE NOT EXISTS (SELECT 1 FROM remote_media r WHERE r.dedup_key = l.dedup_key ")
                .append("AND r.state = 0)");
        if (local.contains("state")) sql.append(" AND l.state = 0");
        if (local.contains("trash_timestamp")) sql.append(" AND IFNULL(l.trash_timestamp, 0) = 0");
        return sql.append(" GROUP BY l.dedup_key ORDER BY MAX(l._id) DESC").toString();
    }

    static String formatReport(List<Item> items, boolean vi, int namesPerReason) {
        if (items.isEmpty()) {
            return vi ? "Mọi thứ trên máy đã được sao lưu." : "Everything on this phone is backed up.";
        }
        StringBuilder out = new StringBuilder()
                .append(items.size()).append(vi ? " mục chưa sao lưu" : " not backed up");
        boolean queued = false;
        for (Item item : items) {
            if (item.reason == Reason.WAITING || item.reason == Reason.RETRYING) queued = true;
        }
        if (!queued) {
            out.append("\n").append(vi ? "Không mục nào đang trong hàng đợi, hãy kiểm tra Sao lưu đã bật chưa."
                    : "Nothing is queued, check that Backup is on.");
        }
        for (Reason reason : Reason.values()) {
            List<Item> group = new ArrayList<>();
            for (Item item : items) {
                if (item.reason == reason) group.add(item);
            }
            if (group.isEmpty()) continue;
            out.append("\n\n").append(vi ? reason.vi : reason.en).append(" (").append(group.size()).append(")");
            for (int i = 0; i < Math.min(namesPerReason, group.size()); i++) {
                Item item = group.get(i);
                out.append("\n• ").append(item.name);
                if (reason == Reason.FAILED) out.append(" — ").append(failureText(item.failureCode, vi));
            }
            if (group.size() > namesPerReason) {
                out.append("\n+").append(group.size() - namesPerReason).append(vi ? " mục nữa" : " more");
            }
        }
        return out.toString();
    }

    private static SQLiteDatabase open(File file, boolean write) {
        // WAL flag keeps Photos' journal mode intact while it has the same file open.
        int flags = write ? SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING
                : SQLiteDatabase.OPEN_READONLY;
        return SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, flags);
    }

    private static List<Item> scan(SQLiteDatabase db, Map<Long, String> fileNames) {
        Set<String> columns = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(local_media)", null)) {
            while (c.moveToNext()) columns.add(c.getString(1));
        }
        List<Item> items = new ArrayList<>();
        try (Cursor c = db.rawQuery(listSql(columns), null)) {
            while (c.moveToNext()) {
                int failure = c.getInt(5);
                Reason reason = classify(c.isNull(4) ? null : c.getInt(4), failure, c.getInt(6), c.getInt(3) != 0);
                if (reason == null) continue;
                String uri = c.getString(1);
                String id = uri.substring(uri.lastIndexOf('/') + 1);
                String file = id.matches("\\d{1,18}") ? fileNames.get(Long.parseLong(id)) : null;
                String folder = c.getString(2);
                String name = (folder == null ? "" : folder + "/") + (file == null ? "#" + id : file);
                items.add(new Item(c.getString(0), name, reason, failure));
            }
        }
        return items;
    }

    /** One MediaStore query; an item it does not list keeps its numeric id. */
    private static Map<Long, String> fileNames(Context ctx) {
        Map<Long, String> names = new HashMap<>();
        String[] columns = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME};
        try (Cursor c = ctx.getContentResolver().query(
                MediaStore.Files.getContentUri("external"), columns, null, null, null)) {
            while (c != null && c.moveToNext()) names.put(c.getLong(0), c.getString(1));
        } catch (Throwable e) {
            PhotosLogger.warn("Backup Doctor file names unavailable", e);
        }
        return names;
    }

    private static void retry(SQLiteDatabase db, List<Item> failed) {
        db.beginTransaction();
        try {
            for (Item item : failed) {
                db.execSQL(RETRY_SQL, new Object[]{item.dedupKey});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new Thread(() -> {
            File file = PhotosBackupHealthMonitor.findActiveGPhotosDb(activity);
            List<Item> items = null;
            if (file != null) {
                try (SQLiteDatabase db = open(file, false)) {
                    items = scan(db, fileNames(activity));
                } catch (Throwable e) {
                    PhotosLogger.warn("Backup Doctor scan failed", e);
                }
            }
            final List<Item> found = items;
            activity.runOnUiThread(() -> show(activity, file, found));
        }).start();
    }

    private static void show(Activity activity, File file, List<Item> items) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (items == null) {
            Toast.makeText(activity, PhotosI18n.t("Could not read the Photos library",
                    "Không đọc được thư viện Photos"), Toast.LENGTH_LONG).show();
            return;
        }
        List<Item> failed = new ArrayList<>();
        for (Item item : items) {
            if (item.reason == Reason.FAILED) failed.add(item);
        }
        String retryLabel = failed.isEmpty() ? null
                : PhotosI18n.t("Retry failed", "Thử lại mục lỗi") + " (" + failed.size() + ")";
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Backup Doctor", "Bác sĩ Backup"),
                PhotosI18n.t("Retry only resets the failed state inside Photos",
                        "Thử lại chỉ đặt lại trạng thái lỗi trong Photos"),
                formatReport(items, PhotosI18n.isVietnamese(), NAMES_PER_REASON), false,
                retryLabel, failed.isEmpty() ? null : () -> new Thread(() -> {
                    String message;
                    try (SQLiteDatabase db = open(file, true)) {
                        retry(db, failed);
                        PhotosHooks.recordHit("backup_doctor_retry");
                        message = PhotosI18n.t("Queued again. Reopen Photos to start the upload.",
                                "Đã đưa lại vào hàng đợi. Mở lại Photos để bắt đầu tải lên.");
                    } catch (Throwable e) {
                        PhotosLogger.warn("Backup Doctor retry failed", e);
                        message = PhotosI18n.t("Retry failed", "Không thử lại được");
                    }
                    final String text = message;
                    activity.runOnUiThread(() -> Toast.makeText(activity, text, Toast.LENGTH_LONG).show());
                }).start(),
                // Without a retry button the primary button is already Close.
                retryLabel == null ? null : PhotosI18n.t("Close", "Đóng"), null, null, null);
    }
}
