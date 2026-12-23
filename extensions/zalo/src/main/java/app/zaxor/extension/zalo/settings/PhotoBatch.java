/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.WindowManager;
import java.io.*;
import java.util.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Explicit export of a bounded selection. Never publish message bodies, paths or contact names. */
final class PhotoBatch {
    static final long MAX_BYTES = 40L * 1024 * 1024;
    static final int MAX_FILES = 20;
    private static final String ACTION = "photos";

    static String suffix(String mime) {
        if (mime == null) return null;
        return switch (mime) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> null;
        };
    }
    static boolean validSize(long size) { return size > 0 && size <= MAX_BYTES; }
    static String folder(String account, String id) {
        String key = ConversationTools.token(account, id);
        return key == null ? null : "Download/Zalo/Chat-" + key.substring(0, 16);
    }
    private static final class Item {
        final File file;
        final long size, modified;
        final String mime, caption;
        Item(File file, BitmapFactory.Options info) {
            this.file = file;
            size = file.length();
            modified = file.lastModified();
            mime = info.outMimeType;
            caption = file.getName().replaceAll("[\\p{Cc}\\p{Cf}]", "") + " · " + info.outWidth + "×" + info.outHeight;
        }
        boolean unchanged() throws IOException {
            return file.equals(file.getCanonicalFile()) && file.isFile() && validSize(size)
                && file.length() == size && file.lastModified() == modified;
        }
    }
    static void prepare(Activity a, String ac, String id, List<File> files) {
        ArrayList<Item> items = new ArrayList<>();
        int inspected = 0;
        for (File file : files) {
            if (!ArchiveTools.photo(file) || !validSize(file.length())) continue;
            if (++inspected > 60 || items.size() >= MAX_FILES || !allowed(a, ac, id)) break;
            BitmapFactory.Options info = new BitmapFactory.Options();
            info.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), info);
            if (info.outWidth > 0 && info.outHeight > 0 && suffix(info.outMimeType) != null) items.add(new Item(file, info));
        }
        Wave901.main.post(() -> choose(a, ac, id, items));
    }
    private static boolean allowed(Activity a, String ac, String id) {
        return !a.isFinishing() && !a.isDestroyed() && Studio.enabled(a, ACTION) && Studio.accessible(a, ac, id);
    }
    private static void choose(Activity a, String ac, String id, List<Item> items) {
        if (!ArchiveTools.visible(a, ac, id, ACTION) || android.os.Build.VERSION.SDK_INT < 29) return;
        if (items.isEmpty()) {
            Wave901.note(a, label(a, "No readable JPEG, PNG or WebP up to 40 MiB", "Không có JPEG, PNG hoặc WebP đọc được tối đa 40 MiB"));
            return;
        }
        String[] names = new String[items.size()];
        for (int i = 0; i < names.length; i++) names[i] = items.get(i).caption;
        boolean[] selected = new boolean[names.length];
        AlertDialog picker = new AlertDialog.Builder(a).setTitle(Studio.title(a, ACTION))
            .setMultiChoiceItems(names, selected, (d, i, value) -> selected[i] = value)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok, (d, which) -> {
                ArrayList<Item> batch = new ArrayList<>();
                for (int i = 0; i < names.length; i++) if (selected[i]) batch.add(items.get(i));
                if (!batch.isEmpty()) confirm(a, ac, id, batch);
            }).create();
        if (picker.getWindow() != null) picker.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        picker.show();
    }
    private static void confirm(Activity a, String ac, String id, List<Item> batch) {
        String path = folder(ac, id);
        if (path == null || !ArchiveTools.visible(a, ac, id, ACTION)) return;
        long bytes = 0;
        for (Item item : batch) bytes += item.size;
        new AlertDialog.Builder(a).setTitle(label(a, "Export selected photos", "Xuất ảnh đã chọn"))
            .setMessage(batch.size() + " · " + android.text.format.Formatter.formatFileSize(a, bytes) + "\n" + path + "\n\n" +
                label(a, "Public copies include original metadata, possibly GPS. No files will be deleted.",
                    "Bản sao công khai giữ siêu dữ liệu gốc, có thể gồm GPS. Không xóa tệp nào."))
            .setNegativeButton(android.R.string.cancel, null).setPositiveButton(android.R.string.ok, (d, i) -> {
                if (!ArchiveTools.visible(a, ac, id, ACTION)) return;
                ArchiveTools.workers.execute(() -> {
                    int saved = 0;
                    for (Item item : batch) {
                        try {
                            if (!allowed(a, ac, id)) break;
                            if (Api29.publish(a, ac, id, path, item)) saved++;
                        } catch (IOException | RuntimeException unavailable) { /* Count only published files. */ }
                    }
                    SessionResults.record(SessionResults.Operation.PHOTOS, SessionResults.files(saved, batch.size()));
                    int count = saved;
                    Wave901.main.post(() -> {
                        if (ArchiveTools.visible(a, ac, id, ACTION)) Wave901.note(a,
                            label(a, "Photos saved", "Ảnh đã lưu") + " · " + count + "/" + batch.size());
                    });
                });
            }).show();
    }
    @android.annotation.TargetApi(29)
    private static final class Api29 {
        private static boolean publish(Activity a, String ac, String id, String path, Item item) throws IOException {
            if (!item.unchanged()) return false;
            ContentResolver resolver = a.getContentResolver();
            ContentValues values = new ContentValues();
            values.put("_display_name", "Photo-" + UUID.randomUUID() + suffix(item.mime));
            values.put("mime_type", item.mime);
            values.put("relative_path", path);
            values.put("is_pending", 1);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return false;
            boolean done = false;
            try {
                try (InputStream in = new FileInputStream(item.file); OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) return false;
                    byte[] buffer = new byte[65536];
                    long remaining = item.size;
                    while (remaining > 0) {
                        int n = in.read(buffer, 0, (int) Math.min(remaining, buffer.length));
                        if (n <= 0) return false;
                        out.write(buffer, 0, n);
                        remaining -= n;
                    }
                    if (in.read() != -1) return false;
                }
                if (!item.unchanged() || !allowed(a, ac, id)) return false;
                values.clear();
                values.put("is_pending", 0);
                done = resolver.update(uri, values, null, null) == 1;
                return done;
            } finally {
                if (!done) resolver.delete(uri, null, null);
            }
        }
    }
}
