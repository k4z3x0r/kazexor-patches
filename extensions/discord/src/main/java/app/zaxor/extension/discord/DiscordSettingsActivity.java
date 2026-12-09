// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordSettingsActivity.java
// Java / Android API 26+ / Strictly exported="false" Aurora X0R v2 Host Activity with Unlock-Gated SAF JSON Backup

package app.zaxor.extension.discord;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;

public final class DiscordSettingsActivity extends Activity {

    private static final int REQ_EXPORT_JSON = 5201;
    private static final int REQ_IMPORT_JSON = 5202;
    private static final int REQ_IMPORT_FONT = 5203;
    private static final int REQ_IMPORT_EMOJI = 5204;
    private static final int REQ_IMPORT_THEME = 5205;
    private static final int MAX_JSON_BYTES = 65536;
    private static final int MAX_THEME_JSON_BYTES = 512 * 1024;
    private static final long MAX_FONT_BYTES = 32L * 1024L * 1024L;
    private static final long MAX_EMOJI_BYTES = 64L * 1024L * 1024L;

    private DiscordSettingsDialog dialog;
    private int pendingSafReq;
    private Uri pendingSafUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        DiscordSettings.init(this);
        DiscordNativeWaveO.init(this);
        DiscordAppLock.applyRecentsShield(this);
        if (DiscordAppLock.isCurrentlyLocked()) {
            DiscordAppLock.showLockCover(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        DiscordAppLock.applyRecentsShield(this);
        DiscordAppLock.runWhenUnlocked(this, () -> {
            if (isFinishing() || isDestroyed()) return;
            showSettingsDialogIfNeeded();
            drainPendingSafResult();
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (DiscordAppLock.isLockEnabled()) {
            app.zaxor.aurora.AuroraComponents.dismissAllForActivity(this);
            if (dialog != null && dialog.isShowing()) {
                try {
                    dialog.hide();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }
        dialog = null;
    }

    private void showSettingsDialogIfNeeded() {
        if (dialog != null) {
            if (!dialog.isShowing()) {
                dialog.show();
            }
            dialog.rebuildUi();
            return;
        }
        dialog = new DiscordSettingsDialog(this);
        dialog.setOnDismissListener(d -> {
            if (!isFinishing()) finish();
        });
        dialog.show();
    }

    public void launchSafExportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/json");
            i.putExtra(Intent.EXTRA_TITLE, "discord-x0r-backup.json");
            startActivityForResult(i, REQ_EXPORT_JSON);
        } catch (Throwable e) {
            DiscordLogger.error("SAF JSON export failed", e);
        }
    }

    public void launchSafImportJson() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_IMPORT_JSON);
        } catch (Throwable e) {
            DiscordLogger.error("SAF JSON import failed", e);
        }
    }

    public void launchSafImportFont() {
        launchSafImport(REQ_IMPORT_FONT, "font/*", new String[]{"application/octet-stream", "*/*"});
    }

    public void launchSafImportEmojiFont() {
        launchSafImport(REQ_IMPORT_EMOJI, "font/*", new String[]{"application/octet-stream", "*/*"});
    }

    public void launchSafImportTheme() {
        launchSafImport(REQ_IMPORT_THEME, "application/json", new String[]{"text/json", "*/*"});
    }

    private void launchSafImport(int requestCode, String mimeType, String[] extraMimeTypes) {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(mimeType);
            intent.putExtra(Intent.EXTRA_MIME_TYPES, extraMimeTypes);
            startActivityForResult(intent, requestCode);
        } catch (Throwable e) {
            DiscordLogger.error("SAF appearance import could not open", e);
            Toast.makeText(this, DiscordI18n.t("Không mở được trình chọn tệp", "Could not open the file picker"), Toast.LENGTH_SHORT).show();
        }
    }

    public void resetAppearanceImports() {
        DiscordNativeWaveO.handleFontBridge("remove", "");
        DiscordNativeWaveO.handleEmojiBridge("remove", "");
        DiscordNativeWaveO.handleMonetBridge("off", "");
        DiscordRuntime.refreshActiveWindow();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        pendingSafReq = requestCode;
        pendingSafUri = data.getData();
        // Deferred until onResume() -> runWhenUnlocked() so App Lock grace expiry is always enforced.
    }

    private void drainPendingSafResult() {
        Uri uri = pendingSafUri;
        int req = pendingSafReq;
        if (uri == null) return;
        pendingSafUri = null;
        pendingSafReq = 0;

        if (req == REQ_EXPORT_JSON) {
            new Thread(() -> {
                try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                    if (out != null) {
                        out.write(DiscordSettings.exportJson().getBytes(StandardCharsets.UTF_8));
                        runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                                DiscordI18n.t("Đã xuất cài đặt ra tệp JSON", "Settings exported to JSON"),
                                Toast.LENGTH_SHORT).show());
                    }
                } catch (Throwable e) {
                    DiscordLogger.error("JSON export write failed", e);
                }
            }, "DiscordX0R-JsonExport").start();
        } else if (req == REQ_IMPORT_JSON) {
            new Thread(() -> {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    if (in == null) return;
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    int n;
                    int total = 0;
                    while ((n = in.read(buf)) != -1) {
                        total += n;
                        if (total > MAX_JSON_BYTES) {
                            runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                                    DiscordI18n.t("Tệp sao lưu quá lớn (tối đa 64 KB)", "Backup exceeds 64 KB"),
                                    Toast.LENGTH_LONG).show());
                            return;
                        }
                        bos.write(buf, 0, n);
                    }
                    final boolean ok = DiscordSettings.importJson(bos.toString(StandardCharsets.UTF_8.name()));
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(this,
                                ok ? DiscordI18n.t("Đã khôi phục cài đặt", "Settings restored")
                                        : DiscordI18n.t("Tệp JSON không hợp lệ", "Invalid Discord X0R JSON"),
                                Toast.LENGTH_SHORT).show();
                        if (ok && dialog != null) {
                            dialog.rebuildUi();
                            DiscordRuntime.refreshActiveWindow();
                        }
                    });
                } catch (Throwable e) {
                    DiscordLogger.error("JSON import read failed", e);
                }
            }, "DiscordX0R-JsonImport").start();
        } else if (req == REQ_IMPORT_FONT || req == REQ_IMPORT_EMOJI || req == REQ_IMPORT_THEME) {
            importAppearanceFile(req, uri);
        }
    }

    private void importAppearanceFile(int requestCode, Uri uri) {
        new Thread(() -> {
            File temporary = null;
            String result = "error:import_failed";
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IOException("Document provider returned no stream");
                if (requestCode == REQ_IMPORT_THEME) {
                    byte[] bytes = readBounded(in, MAX_THEME_JSON_BYTES);
                    result = DiscordNativeWaveO.importJsonTheme(this,
                            new String(bytes, StandardCharsets.UTF_8));
                } else {
                    long max = requestCode == REQ_IMPORT_EMOJI ? MAX_EMOJI_BYTES : MAX_FONT_BYTES;
                    temporary = copyToPrivateCache(in, requestCode, max);
                    JSONObject payload = new JSONObject();
                    payload.put("path", temporary.getCanonicalPath());
                    payload.put("name", requestCode == REQ_IMPORT_EMOJI ? "Custom Emoji Font" : "Custom Font");
                    result = requestCode == REQ_IMPORT_EMOJI
                            ? DiscordNativeWaveO.handleEmojiBridge("import", payload.toString())
                            : DiscordNativeWaveO.handleFontBridge("import", payload.toString());
                }
            } catch (Throwable e) {
                DiscordLogger.error("Discord appearance file import failed", e);
                result = e instanceof IOException && e.getMessage() != null
                        && e.getMessage().contains("too large") ? "error:file_too_large" : "error:import_failed";
            } finally {
                if (temporary != null) temporary.delete();
            }
            final String finalResult = result;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                String message = importResultMessage(requestCode, finalResult);
                Toast.makeText(this, message, finalResult.startsWith("on")
                        || finalResult.startsWith("{\"ok\":true") ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
                if (finalResult.startsWith("on") || finalResult.startsWith("{\"ok\":true")) {
                    if (dialog != null) dialog.rebuildUi();
                    DiscordRuntime.refreshActiveWindow();
                }
            });
        }, "DiscordX0R-AppearanceImport").start();
    }

    private File copyToPrivateCache(InputStream in, int requestCode, long maxBytes) throws IOException {
        File temp = File.createTempFile("discord-import-" + requestCode + "-", ".tmp", getCacheDir());
        boolean complete = false;
        try (OutputStream out = new FileOutputStream(temp)) {
            byte[] buffer = new byte[8192];
            long total = 0L;
            int count;
            while ((count = in.read(buffer)) != -1) {
                total += count;
                if (total > maxBytes) throw new IOException("Selected file is too large");
                out.write(buffer, 0, count);
            }
            complete = true;
            return temp;
        } finally {
            if (!complete) temp.delete();
        }
    }

    private static byte[] readBounded(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
            if (out.size() + count > maxBytes) throw new IOException("Selected file is too large");
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    private String importResultMessage(int requestCode, String result) {
        if (requestCode == REQ_IMPORT_THEME && result.startsWith("on:")) {
            String enablement = enableImportedFeature(DiscordPatchFeature.CUSTOM_JSON_THEMES);
            String[] counts = result.split(":");
            int mapped = counts.length > 1 ? parseCount(counts[1]) : 0;
            int unmapped = counts.length > 2 ? parseCount(counts[2]) : 0;
            int ambiguous = counts.length > 3 ? parseCount(counts[3]) : 0;
            return DiscordI18n.t("Đã nhập theme: " + mapped + " màu; bỏ qua " + unmapped
                    + " màu không có trong bản Discord này và " + ambiguous + " màu mơ hồ. " + enablement,
                    "Theme imported: " + mapped + " colors; skipped " + unmapped
                            + " unavailable and " + ambiguous + " ambiguous colors. " + enablement);
        }
        if (result.startsWith("{\"ok\":true")) {
            DiscordPatchFeature feature = requestCode == REQ_IMPORT_EMOJI
                    ? DiscordPatchFeature.SYSTEM_EMOJI_OVERRIDE : DiscordPatchFeature.CUSTOM_FONT_OVERRIDE;
            String enablement = enableImportedFeature(feature);
            return DiscordI18n.t((requestCode == REQ_IMPORT_EMOJI ? "Đã nhập font emoji. " : "Đã nhập font Discord. ") + enablement,
                    (requestCode == REQ_IMPORT_EMOJI ? "Emoji font imported. " : "Discord font imported. ") + enablement);
        }
        String error = result.startsWith("error:") ? result.substring(6) : "invalid_file";
        if ("no_color_emoji_table".equals(error)) {
            return DiscordI18n.t("Font không có bảng emoji màu được hỗ trợ", "Font has no supported color emoji table");
        }
        if ("not_a_font".equals(error) || "invalid_file".equals(error)) {
            return DiscordI18n.t("Tệp không đúng định dạng hoặc không hợp lệ", "File format is unsupported or invalid");
        }
        if ("file_too_large".equals(error) || "invalid_size".equals(error)) {
            return DiscordI18n.t("Tệp vượt quá giới hạn kích thước", "File exceeds the size limit");
        }
        if ("unsupported_format".equals(error)) {
            return DiscordI18n.t("JSON phải là theme màu Vendetta/Bunny spec 2 hoặc Revenge colors", "JSON must be a Vendetta/Bunny spec 2 or Revenge colors theme");
        }
        if ("no_matching_resources".equals(error)) {
            return DiscordI18n.t("Không tìm thấy màu theme tương thích trong bản Discord này", "No theme colors matched this Discord build");
        }
        if ("too_many_colors".equals(error) || "too_many_mapped_colors".equals(error)) {
            return DiscordI18n.t("Theme có quá nhiều mục màu để nhập an toàn", "Theme contains too many colors to import safely");
        }
        return DiscordI18n.t("Không thể nhập tệp này", "Could not import this file");
    }

    private String enableImportedFeature(DiscordPatchFeature feature) {
        if (!DiscordSettings.isApplied(feature)) {
            return DiscordI18n.t("Hãy chọn patch tương ứng trong Morphe và tạo lại APK để dùng.",
                    "Select the matching patch in Morphe and rebuild the APK to use it.");
        }
        DiscordSettings.setFeatureToggledOn(feature, true);
        return DiscordI18n.t("Đã bật tính năng trong Discord X0R.", "Feature enabled in Discord X0R.");
    }

    private static int parseCount(String value) {
        try {
            return Math.max(0, Integer.parseInt(value));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
