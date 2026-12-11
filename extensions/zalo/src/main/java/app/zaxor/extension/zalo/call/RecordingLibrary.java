/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ChatInfoRows;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * In-app Call Recording Library browser, per-contact recording history viewer (accessible from
 * Zalo's conversation long-press menu and Chat Info), player, sharer, and confined deleter for
 * recordings saved in {@code Music/ZaloRecordings}, {@code Movies/ZaloRecordings}, app-private
 * legacy dirs (API 26-28), or a user-selected SAF folder.
 */
public final class RecordingLibrary {
    private static final String TAG = "RecordingLibrary";
    public static final int MENU_ITEM_ID = 0x5A584352; // "ZXCR"
    public static final int CHAT_INFO_ROW_ID = 0x4e8d;

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern RECORDING_NAME_PATTERN = Pattern.compile(
        ".*_(in|out)_\\d{8}_\\d{6}(?:_\\d+)?\\.(m4a|ogg|mp4|wav)$", Pattern.CASE_INSENSITIVE);
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-recording-library");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final int[] TIME_SLOTS = {
        CallRecordingIndex.SLOT_ALL,
        CallRecordingIndex.SLOT_MORNING,
        CallRecordingIndex.SLOT_NOON,
        CallRecordingIndex.SLOT_AFTERNOON,
        CallRecordingIndex.SLOT_EVENING,
        CallRecordingIndex.SLOT_NIGHT
    };

    private RecordingLibrary() { }

    public static final class Item {
        public final Uri uri;
        public final File file;
        public final String displayName;
        public final long dateAddedMs;
        public final long durationMs;
        public final long sizeBytes;
        public final boolean video;
        public final String convId;
        public final String peerName;
        public final int direction;
        public final boolean group;
        public final long callTimestampMs;
        public final String tag;
        public final String note;

        public Item(Uri uri, File file, String displayName, long dateAddedMs, long durationMs, long sizeBytes, boolean video) {
            this(uri, file, displayName, dateAddedMs, durationMs, sizeBytes, video, null, null, -1, false, 0L, "", "");
        }

        public Item(
                Uri uri,
                File file,
                String displayName,
                long dateAddedMs,
                long durationMs,
                long sizeBytes,
                boolean video,
                String convId,
                String peerName,
                int direction,
                boolean group,
                long callTimestampMs
        ) {
            this(uri, file, displayName, dateAddedMs, durationMs, sizeBytes, video,
                convId, peerName, direction, group, callTimestampMs, "", "");
        }

        public Item(
                Uri uri,
                File file,
                String displayName,
                long dateAddedMs,
                long durationMs,
                long sizeBytes,
                boolean video,
                String convId,
                String peerName,
                int direction,
                boolean group,
                long callTimestampMs,
                String tag,
                String note
        ) {
            this.uri = uri;
            this.file = file;
            this.displayName = displayName == null ? "" : displayName;
            this.dateAddedMs = dateAddedMs;
            this.durationMs = Math.max(0L, durationMs);
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.video = video;

            CallRecordingIndex.ParsedFilename parsed = CallRecordingIndex.parseFilename(this.displayName);
            this.convId = convId == null ? "" : convId.trim();
            if (peerName != null && !peerName.trim().isEmpty()) {
                this.peerName = peerName.trim();
            } else if (parsed != null && !parsed.peerDisplay.isEmpty() && !"call".equalsIgnoreCase(parsed.peerDisplay)) {
                this.peerName = parsed.peerDisplay;
            } else {
                this.peerName = "";
            }
            if (direction == CallRecordingIndex.DIRECTION_INCOMING
                    || direction == CallRecordingIndex.DIRECTION_OUTGOING
                    || direction == CallRecordingIndex.DIRECTION_UNKNOWN) {
                this.direction = direction;
            } else if (parsed != null) {
                this.direction = parsed.direction;
            } else {
                this.direction = CallRecordingIndex.DIRECTION_UNKNOWN;
            }
            this.group = group || (parsed != null && parsed.group);
            if (callTimestampMs > 0L) {
                this.callTimestampMs = callTimestampMs;
            } else if (parsed != null && parsed.timestampMs > 0L) {
                this.callTimestampMs = parsed.timestampMs;
            } else {
                this.callTimestampMs = dateAddedMs;
            }
            this.tag = CallRecordingIndex.normalizeTag(tag);
            String cleanNote = note == null ? "" : note.trim();
            this.note = cleanNote.length() > CallRecordingIndex.MAX_NOTE_LENGTH
                ? cleanNote.substring(0, CallRecordingIndex.MAX_NOTE_LENGTH) : cleanNote;
        }

        Item withMetadata(String newTag, String newNote) {
            return new Item(uri, file, displayName, dateAddedMs, durationMs, sizeBytes, video,
                convId, peerName, direction, group, callTimestampMs, newTag, newNote);
        }

        public long effectiveTimestampMs() {
            return callTimestampMs > 0L ? callTimestampMs : dateAddedMs;
        }

        public String uniqueKey() {
            if (uri != null) return uri.toString();
            if (file != null) return file.getAbsolutePath();
            return displayName + ":" + dateAddedMs + ":" + sizeBytes;
        }
    }

    /** True when call recording (in-call button or auto-record) is active in preferences. */
    public static boolean isCallRecordingEnabled(Context context) {
        if (context == null) return false;
        return ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING, true)
            || ZaxorPrefs.bool(context, ZaxorPrefs.CALL_RECORDING_AUTO, false);
    }

    /** Called by {@code ConversationMenuRegistry} when {@code CallRecordingPatch} is applied. */
    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isCallRecordingEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                    boolean dark = ZaloUi.isDarkMode(context, null);
                    String convTitle = ConversationMenuRegistry.extractConversationTitle(row, convId);
                    int cachedCount = CallRecordingIndex.countForConversationCached(context, convId, convTitle);
                    Drawable icon = ZaloUi.zdsIcon(context, "call", dark);
                    if (icon == null) icon = ZaloUi.zdsIcon(context, "mic", dark);
                    String baseLabel = vi ? "Cuộc gọi ghi âm" : "Call recordings";
                    String label = cachedCount > 0 ? (baseLabel + " (" + cachedCount + ")") : baseLabel;
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, label));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "append call recordings menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                String convTitle = ConversationMenuRegistry.extractConversationTitle(row, convId);
                showForConversation(context, convId, convTitle);
                return true;
            }
        });
    }

    /** Called by {@code ChatInfoRows} when {@code CallRecordingPatch} is applied. */
    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CALL_RECORDING; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CALL_RECORDING);
                if (!isCallRecordingEnabled(context)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, context);
                String name = chat.name();
                int count = CallRecordingIndex.countForConversationCached(context, chat.uid, name);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_call_line_24", "zds_ic_mic_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = count > 0
                    ? (vi ? (count + " bản ghi · Phân loại gọi đến / gọi đi & khung giờ")
                        : (count + " recordings · Filter incoming / outgoing & time slot"))
                    : (vi ? "Xem danh sách cuộc gọi đã ghi âm của liên hệ này"
                        : "Browse recorded calls for this conversation");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Cuộc gọi ghi âm (X0R)" : "Call recordings (X0R)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                showForConversation(null, chat.uid, chat.name());
                return false;
            }
        });
    }

    /** Pure query matcher (Vietnamese diacritic-insensitive) for unit tests and search bar. */
    public static boolean matchesQuery(String displayName, String query) {
        if (query == null || query.trim().isEmpty()) return true;
        if (displayName == null || displayName.isEmpty()) return false;
        return normalize(displayName).contains(normalize(query));
    }

    public static String normalize(String raw) {
        if (raw == null) return "";
        return COMBINING_MARKS.matcher(Normalizer.normalize(raw, Normalizer.Form.NFD))
            .replaceAll("")
            .toLowerCase(Locale.ROOT)
            .replace('đ', 'd')
            .trim();
    }

    public static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format(Locale.US, "%d:%02d", min, sec);
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    /** Opens the per-contact Call Recording History page for a conversation from messages list / Chat Info. */
    public static void showForConversation(Context context, String convId, String chatName) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.CALL_RECORDING, activity);
        if (convId != null && !convId.isEmpty()
                && BiometricLock.locksChats(activity) && BiometricLock.isChatLocked(activity, convId)) {
            BiometricLock.guardSensitiveAction(activity,
                vi ? "Xác thực để xem cuộc gọi ghi âm của hội thoại đã khóa"
                    : "Authenticate to view call recordings for locked chat",
                () -> showInternal(activity, darkMode, vi, convId, chatName));
            return;
        }
        showInternal(activity, darkMode, vi, convId, chatName);
    }

    /** Opens the full-screen Call Recording Library dialog inside Zaxor Settings. */
    public static void show(Context context, boolean darkMode, boolean vietnamese) {
        showInternal(context, darkMode, vietnamese, null, null);
    }

    private static void showInternal(
            Context context,
            boolean darkMode,
            boolean vietnamese,
            String filterConvId,
            String filterTitle
    ) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        boolean perContact = (filterConvId != null && !filterConvId.trim().isEmpty())
            || (filterTitle != null && !filterTitle.trim().isEmpty());
        String displayPeer = (filterTitle != null && !filterTitle.trim().isEmpty())
            ? filterTitle.trim()
            : (filterConvId == null ? "" : filterConvId.trim());
        String pageTitle = perContact
            ? (vietnamese ? ("Cuộc gọi ghi âm · " + displayPeer) : ("Call recordings · " + displayPeer))
            : (vietnamese ? "Thư viện ghi âm" : "Recording library");

        Dialog page = ZaloUi.page(context, pageTitle, darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        final MediaPlayer[] activePlayer = { null };
        final String[] playingKey = { null };
        final int[] playToken = { 0 };
        final boolean[] playerPaused = { false };
        final int[] playbackSpeedPct = {
            CallRecordingIndex.sanitizePlaybackSpeedPct(
                ZaxorPrefs.integer(appCtx, ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT, 100))
        };
        final Runnable[] tickerRef = { null };
        final Runnable stopTicker = () -> {
            if (tickerRef[0] != null) {
                MAIN.removeCallbacks(tickerRef[0]);
                tickerRef[0] = null;
            }
        };
        page.setOnDismissListener(d -> {
            playToken[0]++;
            playingKey[0] = null;
            playerPaused[0] = false;
            stopTicker.run();
            releasePlayer(activePlayer);
        });

        // Summary stats card (Total · Incoming · Outgoing)
        TextView summaryView = new TextView(context);
        summaryView.setText(vietnamese ? "Đang quét bản ghi cuộc gọi..." : "Scanning call recordings...");
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        summaryView.setTypeface(Typeface.DEFAULT_BOLD);
        summaryView.setTextColor(ZaloUi.primaryText(context, darkMode));
        GradientDrawable summaryBg = new GradientDrawable();
        summaryBg.setCornerRadius(ZaloUi.px(context, 12));
        summaryBg.setColor(darkMode ? 0xFF1A202B : 0xFFEEF4FF);
        summaryBg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF2B374B : 0xFFD2E2FF);
        summaryView.setBackground(summaryBg);
        summaryView.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10),
            ZaloUi.px(context, 14), ZaloUi.px(context, 10));
        LinearLayout.LayoutParams summaryLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryLp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 10),
            ZaloUi.px(context, 16), ZaloUi.px(context, 8));
        list.addView(summaryView, summaryLp);

        // Direction filter strip: All / Incoming / Outgoing
        HorizontalScrollView dirScroll = new HorizontalScrollView(context);
        dirScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout dirRow = new LinearLayout(context);
        dirRow.setOrientation(LinearLayout.HORIZONTAL);
        dirRow.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 2),
            ZaloUi.px(context, 16), ZaloUi.px(context, 4));
        dirScroll.addView(dirRow);
        list.addView(dirScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Time-slot filter strip: All times / Morning / Noon / Afternoon / Evening / Night
        HorizontalScrollView slotScroll = new HorizontalScrollView(context);
        slotScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout slotRow = new LinearLayout(context);
        slotRow.setOrientation(LinearLayout.HORIZONTAL);
        slotRow.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 2),
            ZaloUi.px(context, 16), ZaloUi.px(context, 4));
        slotScroll.addView(slotRow);
        list.addView(slotScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Tag filter strip: All tags / Important / Work / Client / Family / Callback
        HorizontalScrollView tagScroll = new HorizontalScrollView(context);
        tagScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tagRow = new LinearLayout(context);
        tagRow.setOrientation(LinearLayout.HORIZONTAL);
        tagRow.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 2),
            ZaloUi.px(context, 16), ZaloUi.px(context, 6));
        tagScroll.addView(tagRow);
        list.addView(tagScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Search input
        EditText search = new EditText(context);
        search.setHint(perContact
            ? (vietnamese ? "Tìm theo ghi chú, nhãn, ngày giờ hoặc tệp..." : "Search by note, tag, date, or filename...")
            : (vietnamese ? "Tìm theo tên người gọi, ghi chú hoặc tệp..." : "Search by caller, note, or filename..."));
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setTextColor(ZaloUi.primaryText(context, darkMode));
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setCornerRadius(ZaloUi.px(context, 12));
        searchBg.setColor(darkMode ? 0xFF1F232B : 0xFFF1F3F7);
        search.setBackground(searchBg);
        search.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10),
            ZaloUi.px(context, 14), ZaloUi.px(context, 10));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 4),
            ZaloUi.px(context, 16), ZaloUi.px(context, 8));
        list.addView(search, searchLp);

        LinearLayout itemsBox = new LinearLayout(context);
        itemsBox.setOrientation(LinearLayout.VERTICAL);
        list.addView(itemsBox, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final List<Item> allItems = new ArrayList<>();
        final int[] selectedDir = { CallRecordingIndex.DIRECTION_ALL };
        final int[] selectedSlot = { CallRecordingIndex.SLOT_ALL };
        final String[] selectedTag = { CallRecordingIndex.TAG_ALL };
        final boolean[] loaded = { false };

        final SimpleDateFormat dayKeyFmt = new SimpleDateFormat("yyyyMMdd", Locale.US);
        final SimpleDateFormat dayHeaderFmt = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        final SimpleDateFormat timeFullFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
        final SimpleDateFormat timeShortFmt = new SimpleDateFormat("HH:mm", Locale.US);

        final TextView[] dirChips = new TextView[3];
        final int[] dirValues = {
            CallRecordingIndex.DIRECTION_ALL,
            CallRecordingIndex.DIRECTION_INCOMING,
            CallRecordingIndex.DIRECTION_OUTGOING
        };
        final TextView[] slotChips = new TextView[TIME_SLOTS.length];
        final String[] tagValues = {
            CallRecordingIndex.TAG_ALL,
            CallRecordingIndex.TAG_IMPORTANT,
            CallRecordingIndex.TAG_WORK,
            CallRecordingIndex.TAG_CLIENT,
            CallRecordingIndex.TAG_FAMILY,
            CallRecordingIndex.TAG_CALLBACK
        };
        final TextView[] tagChips = new TextView[tagValues.length];

        final Runnable[] renderRef = new Runnable[1];

        for (int i = 0; i < dirValues.length; i++) {
            final int dirVal = dirValues[i];
            TextView chip = makeFilterChip(context, "", false, darkMode, dirVal);
            chip.setOnClickListener(v -> {
                if (selectedDir[0] != dirVal) {
                    selectedDir[0] = dirVal;
                    if (renderRef[0] != null) renderRef[0].run();
                }
            });
            dirChips[i] = chip;
            dirRow.addView(chip);
        }

        for (int i = 0; i < TIME_SLOTS.length; i++) {
            final int slotVal = TIME_SLOTS[i];
            TextView chip = makeFilterChip(context,
                CallRecordingIndex.timeSlotLabel(slotVal, vietnamese, true),
                slotVal == CallRecordingIndex.SLOT_ALL, darkMode, CallRecordingIndex.DIRECTION_ALL);
            chip.setOnClickListener(v -> {
                if (selectedSlot[0] != slotVal) {
                    selectedSlot[0] = slotVal;
                    if (renderRef[0] != null) renderRef[0].run();
                }
            });
            slotChips[i] = chip;
            slotRow.addView(chip);
        }

        for (int i = 0; i < tagValues.length; i++) {
            final String tagVal = tagValues[i];
            TextView chip = makeFilterChip(context,
                CallRecordingIndex.tagLabel(tagVal, vietnamese),
                CallRecordingIndex.TAG_ALL.equals(tagVal), darkMode, CallRecordingIndex.DIRECTION_ALL);
            chip.setOnClickListener(v -> {
                if (!tagVal.equals(selectedTag[0])) {
                    selectedTag[0] = tagVal;
                    if (renderRef[0] != null) renderRef[0].run();
                }
            });
            tagChips[i] = chip;
            tagRow.addView(chip);
        }

        renderRef[0] = new Runnable() {
            @Override
            public void run() {
                if (!page.isShowing()) return;
                stopTicker.run();
                int totalIn = 0;
                int totalOut = 0;
                for (Item it : allItems) {
                    if (it.direction == CallRecordingIndex.DIRECTION_INCOMING) totalIn++;
                    else if (it.direction == CallRecordingIndex.DIRECTION_OUTGOING) totalOut++;
                }

                // Update direction chips with live counts
                dirChips[0].setText((vietnamese ? "Tất cả" : "All") + " (" + allItems.size() + ")");
                dirChips[1].setText((vietnamese ? "↙ Cuộc gọi đến" : "↙ Incoming") + " (" + totalIn + ")");
                dirChips[2].setText((vietnamese ? "↗ Cuộc gọi đi" : "↗ Outgoing") + " (" + totalOut + ")");
                for (int i = 0; i < dirValues.length; i++) {
                    styleFilterChip(context, dirChips[i], selectedDir[0] == dirValues[i], darkMode, dirValues[i]);
                }
                for (int i = 0; i < TIME_SLOTS.length; i++) {
                    styleFilterChip(context, slotChips[i], selectedSlot[0] == TIME_SLOTS[i], darkMode,
                        CallRecordingIndex.DIRECTION_ALL);
                }
                for (int i = 0; i < tagValues.length; i++) {
                    styleFilterChip(context, tagChips[i], tagValues[i].equals(selectedTag[0]), darkMode,
                        CallRecordingIndex.DIRECTION_ALL);
                }

                itemsBox.removeAllViews();
                if (!loaded[0]) return;

                String q = search.getText() == null ? "" : search.getText().toString();
                List<Item> filtered = new ArrayList<>();
                for (Item item : allItems) {
                    if (CallRecordingIndex.matchesFilters(
                            item.direction, item.effectiveTimestampMs(), item.displayName, item.peerName,
                            item.tag, item.note, selectedDir[0], selectedSlot[0], selectedTag[0], q, null)) {
                        filtered.add(item);
                    }
                }

                if (allItems.isEmpty()) {
                    summaryView.setText(perContact
                        ? (vietnamese
                            ? ("Chưa có bản ghi cuộc gọi nào với " + displayPeer)
                            : ("No recorded calls yet with " + displayPeer))
                        : (vietnamese
                            ? "Chưa có bản ghi cuộc gọi nào trong bộ nhớ"
                            : "No saved call recordings found"));
                    itemsBox.addView(buildEmptyCard(context, page, perContact, displayPeer, darkMode, vietnamese));
                    return;
                }

                summaryView.setText(vietnamese
                    ? ("Tổng: " + allItems.size() + " cuộc · ↙ " + totalIn + " đến · ↗ " + totalOut + " đi"
                        + (filtered.size() != allItems.size() ? (" (lọc: " + filtered.size() + ")") : ""))
                    : ("Total: " + allItems.size() + " calls · ↙ " + totalIn + " in · ↗ " + totalOut + " out"
                        + (filtered.size() != allItems.size() ? (" (showing: " + filtered.size() + ")") : "")));

                if (filtered.isEmpty()) {
                    TextView noMatch = ZaloUi.text(context,
                        vietnamese ? "Không có bản ghi nào khớp bộ lọc cuộc gọi / khung giờ đang chọn."
                            : "No recordings match the selected direction / time slot filter.",
                        darkMode);
                    noMatch.setTextColor(ZaloUi.secondaryText(darkMode));
                    noMatch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    noMatch.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 22),
                        ZaloUi.px(context, 20), ZaloUi.px(context, 22));
                    itemsBox.addView(noMatch);
                    return;
                }

                Calendar nowCal = Calendar.getInstance();
                String todayKey = dayKeyFmt.format(nowCal.getTime());
                nowCal.add(Calendar.DAY_OF_YEAR, -1);
                String yesterdayKey = dayKeyFmt.format(nowCal.getTime());
                String lastDayKey = null;

                for (Item item : filtered) {
                    long ts = item.effectiveTimestampMs();
                    Date date = new Date(ts);
                    String dayKey = dayKeyFmt.format(date);
                    if (!dayKey.equals(lastDayKey)) {
                        lastDayKey = dayKey;
                        String dayTitle;
                        if (dayKey.equals(todayKey)) {
                            dayTitle = (vietnamese ? "Hôm nay · " : "Today · ") + dayHeaderFmt.format(date);
                        } else if (dayKey.equals(yesterdayKey)) {
                            dayTitle = (vietnamese ? "Hôm qua · " : "Yesterday · ") + dayHeaderFmt.format(date);
                        } else {
                            dayTitle = dayHeaderFmt.format(date);
                        }
                        TextView dayHdr = new TextView(context);
                        dayHdr.setText(dayTitle);
                        dayHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        dayHdr.setTypeface(Typeface.DEFAULT_BOLD);
                        dayHdr.setTextColor(ZaloUi.groupColor(darkMode));
                        dayHdr.setPadding(ZaloUi.px(context, 18), ZaloUi.px(context, 10),
                            ZaloUi.px(context, 18), ZaloUi.px(context, 4));
                        itemsBox.addView(dayHdr);
                    }
                    itemsBox.addView(buildItemRow(context, appCtx, page, item, perContact,
                        dayHeaderFmt, timeFullFmt, timeShortFmt, darkMode, vietnamese,
                        activePlayer, playingKey, playToken, playerPaused, playbackSpeedPct,
                        tickerRef, stopTicker, this,
                        updated -> {
                            int idx = allItems.indexOf(item);
                            if (idx >= 0) allItems.set(idx, updated);
                            this.run();
                        },
                        () -> {
                            allItems.remove(item);
                            this.run();
                        }));
                }
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { renderRef[0].run(); }
        });

        renderRef[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        IO.execute(() -> {
            List<Item> scanned = scanEnrichedRecordings(appCtx, filterConvId, filterTitle);
            MAIN.post(() -> {
                if (!page.isShowing()) return;
                allItems.clear();
                allItems.addAll(scanned);
                loaded[0] = true;
                renderRef[0].run();
            });
        });
    }

    private static View buildEmptyCard(
            Context context,
            Dialog page,
            boolean perContact,
            String displayPeer,
            boolean darkMode,
            boolean vietnamese
    ) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        bg.setColor(darkMode ? 0xFF1A1E26 : 0xFFF7F9FC);
        bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF2B313D : 0xFFE3E8F0);
        box.setBackground(bg);
        int pad = ZaloUi.px(context, 16);
        box.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 8), ZaloUi.px(context, 16), ZaloUi.px(context, 12));
        box.setLayoutParams(lp);

        TextView msg = new TextView(context);
        msg.setText(perContact
            ? (vietnamese
                ? ("Chưa tìm thấy cuộc gọi ghi âm nào của " + displayPeer
                    + ".\n\nKhi bạn bấm nút ghi âm trong cuộc gọi (hoặc bật Tự động ghi âm ở Cài đặt Zalo X0R), mọi cuộc gọi đến & gọi đi kèm khung giờ sẽ tự động lưu gọn tại đây.")
                : ("No recorded calls found for " + displayPeer
                    + ".\n\nTap the Record button during a call (or enable Auto-record in Zalo X0R Settings) to automatically index incoming & outgoing calls with time slots here."))
            : (vietnamese
                ? "Chưa có bản ghi nào trong Music/ZaloRecordings hoặc Movies/ZaloRecordings."
                : "No recordings found in Music/ZaloRecordings or Movies/ZaloRecordings."));
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        msg.setLineSpacing(0f, 1.25f);
        msg.setTextColor(ZaloUi.secondaryText(darkMode));
        box.addView(msg);

        if (perContact) {
            TextView openAll = pillButton(context,
                vietnamese ? "Xem toàn bộ thư viện ghi âm" : "Open full recording library",
                0xFF0068FF, 0xFFFFFFFF);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnLp.topMargin = ZaloUi.px(context, 12);
            openAll.setLayoutParams(btnLp);
            openAll.setOnClickListener(v -> {
                page.dismiss();
                show(context, darkMode, vietnamese);
            });
            box.addView(openAll);
        }
        return box;
    }

    private static TextView makeFilterChip(Context context, String text, boolean active, boolean darkMode, int dirHint) {
        TextView chip = new TextView(context);
        chip.setText(text);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setSingleLine(true);
        chip.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6),
            ZaloUi.px(context, 12), ZaloUi.px(context, 6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 8));
        chip.setLayoutParams(lp);
        styleFilterChip(context, chip, active, darkMode, dirHint);
        return chip;
    }

    private static void styleFilterChip(Context context, TextView chip, boolean active, boolean darkMode, int dirHint) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 16));
        int accent = dirHint == CallRecordingIndex.DIRECTION_INCOMING
            ? (darkMode ? 0xFF15803D : 0xFF16A34A)
            : (darkMode ? 0xFF1D6CE0 : 0xFF0068FF);
        if (active) {
            bg.setColor(accent);
            chip.setTextColor(0xFFFFFFFF);
        } else {
            bg.setColor(darkMode ? 0xFF1E232D : 0xFFF1F3F7);
            bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF303847 : 0xFFDCE2EC);
            chip.setTextColor(ZaloUi.primaryText(context, darkMode));
        }
        chip.setBackground(bg);
    }

    private interface ItemConsumer {
        void accept(Item updated);
    }

    private static View buildItemRow(
            Context context,
            Context appCtx,
            Dialog page,
            Item item,
            boolean perContact,
            SimpleDateFormat dayFmt,
            SimpleDateFormat timeFullFmt,
            SimpleDateFormat timeShortFmt,
            boolean darkMode,
            boolean vietnamese,
            MediaPlayer[] activePlayer,
            String[] playingKey,
            int[] playToken,
            boolean[] playerPaused,
            int[] playbackSpeedPct,
            Runnable[] tickerRef,
            Runnable stopTicker,
            Runnable refresh,
            ItemConsumer onMetadataUpdated,
            Runnable onDeleted
    ) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 13));
        bg.setColor(darkMode ? 0xFF1A1E26 : 0xFFFFFFFF);
        bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF2B313D : 0xFFE5E9F0);
        card.setBackground(bg);
        int pad = ZaloUi.px(context, 12);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(ZaloUi.px(context, 16), ZaloUi.px(context, 4), ZaloUi.px(context, 16), ZaloUi.px(context, 6));
        card.setLayoutParams(lp);

        // Badge row: Direction (Incoming/Outgoing) + Time Slot + Media Type
        LinearLayout badges = new LinearLayout(context);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setGravity(Gravity.CENTER_VERTICAL);

        boolean incoming = item.direction == CallRecordingIndex.DIRECTION_INCOMING;
        boolean outgoing = item.direction == CallRecordingIndex.DIRECTION_OUTGOING;
        String dirText = incoming
            ? (vietnamese ? "↙ Cuộc gọi đến" : "↙ Incoming")
            : outgoing
                ? (vietnamese ? "↗ Cuộc gọi đi" : "↗ Outgoing")
                : (vietnamese ? "Cuộc gọi" : "Call");
        int dirBg = incoming
            ? (darkMode ? 0xFF143524 : 0xFFE8F8EE)
            : outgoing
                ? (darkMode ? 0xFF152947 : 0xFFE7F0FF)
                : (darkMode ? 0xFF282E3A : 0xFFEDF0F5);
        int dirFg = incoming
            ? (darkMode ? 0xFF4ADE80 : 0xFF15803D)
            : outgoing
                ? (darkMode ? 0xFF60A5FA : 0xFF0068FF)
                : ZaloUi.secondaryText(darkMode);
        badges.addView(makeBadge(context, dirText, dirBg, dirFg));

        long ts = item.effectiveTimestampMs();
        Date callDate = new Date(ts);
        int slot = CallRecordingIndex.timeSlotOf(ts);
        String slotBadgeText = CallRecordingIndex.timeSlotLabel(slot, vietnamese, false)
            + " · " + timeShortFmt.format(callDate);
        badges.addView(makeBadge(context, slotBadgeText,
            darkMode ? 0xFF2B2440 : 0xFFF3EEFF,
            darkMode ? 0xFFC4B5FD : 0xFF6D28D9));

        String typeLabel = item.video ? "VIDEO" : "AUDIO";
        if (item.group) typeLabel = typeLabel + " · " + (vietnamese ? "NHÓM" : "GROUP");
        badges.addView(makeBadge(context, typeLabel,
            darkMode ? 0xFF252B36 : 0xFFF1F4F9,
            ZaloUi.secondaryText(darkMode)));

        if (!item.tag.isEmpty()) {
            int[] tagColors = tagBadgeColors(item.tag, darkMode);
            badges.addView(makeBadge(context, CallRecordingIndex.tagLabel(item.tag, vietnamese),
                tagColors[0], tagColors[1]));
        }

        card.addView(badges);

        // Title line: Caller/Time clearly highlighted
        TextView title = new TextView(context);
        if (perContact) {
            title.setText(dayFmt.format(callDate) + (vietnamese ? " lúc " : " at ") + timeFullFmt.format(callDate));
        } else {
            String headline = !item.peerName.isEmpty() ? item.peerName : item.displayName;
            title.setText(headline);
        }
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(ZaloUi.primaryText(context, darkMode));
        title.setPadding(0, ZaloUi.px(context, 7), 0, 0);
        card.addView(title);

        // Metadata line: duration + size + file name
        StringBuilder meta = new StringBuilder();
        if (!perContact) {
            meta.append(dayFmt.format(callDate)).append(" ").append(timeFullFmt.format(callDate)).append(" · ");
        }
        if (item.durationMs > 0L) {
            meta.append(vietnamese ? "Thời lượng " : "Duration ").append(formatDuration(item.durationMs)).append(" · ");
        }
        if (item.sizeBytes > 0L) {
            meta.append(formatSize(item.sizeBytes)).append(" · ");
        }
        meta.append(item.displayName);
        TextView sub = new TextView(context);
        sub.setText(meta.toString());
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTextColor(ZaloUi.secondaryText(darkMode));
        sub.setPadding(0, ZaloUi.px(context, 3), 0, ZaloUi.px(context, item.note.isEmpty() ? 9 : 6));
        card.addView(sub);

        if (!item.note.isEmpty()) {
            TextView noteBox = new TextView(context);
            noteBox.setText("\uD83D\uDCDD " + item.note);
            noteBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            noteBox.setTextColor(ZaloUi.primaryText(context, darkMode));
            GradientDrawable noteBg = new GradientDrawable();
            noteBg.setCornerRadius(ZaloUi.px(context, 9));
            noteBg.setColor(darkMode ? 0xFF222834 : 0xFFF5F7FB);
            noteBox.setBackground(noteBg);
            noteBox.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 6),
                ZaloUi.px(context, 10), ZaloUi.px(context, 6));
            LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            noteLp.bottomMargin = ZaloUi.px(context, 9);
            card.addView(noteBox, noteLp);
        }

        final String itemKey = item.uniqueKey();
        boolean isPlaying = itemKey.equals(playingKey[0]) && activePlayer[0] != null;

        // Pro inline audio player bar with live SeekBar, Pause/Resume & Speed toggle (1x / 1.25x / 1.5x / 2x)
        if (isPlaying && !item.video) {
            card.addView(buildActivePlayerBar(context, appCtx, page, item, darkMode, vietnamese,
                activePlayer, playingKey, playToken, playerPaused, playbackSpeedPct, tickerRef, stopTicker, refresh));
        }

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

        TextView playBtn = pillButton(context,
            isPlaying ? (vietnamese ? "Dừng" : "Stop") : (vietnamese ? "Phát" : "Play"),
            0xFF0068FF, 0xFFFFFFFF);
        playBtn.setOnClickListener(v -> {
            if (item.video) {
                openVideoExternal(context, item, vietnamese);
                return;
            }
            if (itemKey.equals(playingKey[0]) && activePlayer[0] != null) {
                playToken[0]++;
                stopTicker.run();
                playerPaused[0] = false;
                releasePlayer(activePlayer);
                playingKey[0] = null;
                refresh.run();
                return;
            }
            playToken[0]++;
            final int myToken = playToken[0];
            stopTicker.run();
            playerPaused[0] = false;
            releasePlayer(activePlayer);
            playingKey[0] = null;
            MediaPlayer mp = null;
            try {
                mp = new MediaPlayer();
                if (item.uri != null) {
                    mp.setDataSource(appCtx, item.uri);
                } else if (item.file != null) {
                    mp.setDataSource(item.file.getAbsolutePath());
                } else {
                    safeRelease(mp);
                    return;
                }
                final MediaPlayer created = mp;
                mp.setOnPreparedListener(p -> {
                    if (myToken != playToken[0] || !page.isShowing()) {
                        safeRelease(p);
                        return;
                    }
                    try {
                        applyPlaybackSpeed(p, playbackSpeedPct[0]);
                        p.start();
                        refresh.run();
                    } catch (RuntimeException failure) {
                        ZaxorLog.w(Patch.CALL_RECORDING, TAG, "playback start failed", failure);
                        stopTicker.run();
                        playerPaused[0] = false;
                        releasePlayer(activePlayer);
                        playingKey[0] = null;
                        refresh.run();
                    }
                });
                mp.setOnCompletionListener(p -> {
                    if (myToken != playToken[0]) return;
                    stopTicker.run();
                    playerPaused[0] = false;
                    releasePlayer(activePlayer);
                    playingKey[0] = null;
                    refresh.run();
                });
                mp.setOnErrorListener((p, what, extra) -> {
                    if (myToken != playToken[0]) {
                        safeRelease(p);
                        return true;
                    }
                    stopTicker.run();
                    playerPaused[0] = false;
                    releasePlayer(activePlayer);
                    playingKey[0] = null;
                    refresh.run();
                    Toast.makeText(appCtx, vietnamese ? "Không thể phát tệp này" : "Unable to play recording",
                        Toast.LENGTH_SHORT).show();
                    return true;
                });
                activePlayer[0] = created;
                playingKey[0] = itemKey;
                refresh.run();
                created.prepareAsync();
            } catch (Exception failure) {
                ZaxorLog.w(Patch.CALL_RECORDING, TAG, "playback failed", failure);
                if (mp != null && activePlayer[0] != mp) safeRelease(mp);
                stopTicker.run();
                playerPaused[0] = false;
                releasePlayer(activePlayer);
                playingKey[0] = null;
                refresh.run();
                Toast.makeText(appCtx, vietnamese ? "Không thể phát tệp này" : "Unable to play recording",
                    Toast.LENGTH_SHORT).show();
            }
        });
        actions.addView(playBtn);

        TextView noteBtn = pillButton(context,
            item.note.isEmpty() && item.tag.isEmpty()
                ? (vietnamese ? "Ghi chú" : "Note")
                : (vietnamese ? "Sửa chú thích" : "Edit note"),
            darkMode ? 0xFF282442 : 0xFFF3EEFF,
            darkMode ? 0xFFC4B5FD : 0xFF6D28D9);
        noteBtn.setOnClickListener(v -> showNoteAndTagDialog(
            context, appCtx, item, darkMode, vietnamese, onMetadataUpdated));
        actions.addView(noteBtn);

        TextView shareBtn = pillButton(context, vietnamese ? "Chia sẻ" : "Share",
            darkMode ? 0xFF2B3240 : 0xFFE9EEF7, ZaloUi.primaryText(context, darkMode));
        shareBtn.setOnClickListener(v -> shareItem(context, item, vietnamese));
        actions.addView(shareBtn);

        TextView delBtn = pillButton(context, vietnamese ? "Xóa" : "Delete",
            darkMode ? 0xFF3A1E24 : 0xFFFDECEC, darkMode ? 0xFFFF7B8B : 0xFFC81E32);
        int dialogTheme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        delBtn.setOnClickListener(v -> new AlertDialog.Builder(context, dialogTheme)
            .setTitle(vietnamese ? "Xóa bản ghi?" : "Delete recording?")
            .setMessage(item.displayName)
            .setPositiveButton(vietnamese ? "Xóa" : "Delete", (dlg, which) -> {
                if (itemKey.equals(playingKey[0])) {
                    playToken[0]++;
                    stopTicker.run();
                    playerPaused[0] = false;
                    releasePlayer(activePlayer);
                    playingKey[0] = null;
                }
                IO.execute(() -> {
                    boolean ok = deleteItem(appCtx, item);
                    MAIN.post(() -> {
                        if (!page.isShowing()) return;
                        if (ok) {
                            onDeleted.run();
                        } else {
                            Toast.makeText(appCtx, vietnamese ? "Không xóa được tệp" : "Failed to delete file",
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            })
            .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
            .show());
        actions.addView(delBtn);

        card.addView(actions);
        return card;
    }

    private static View buildActivePlayerBar(
            Context context,
            Context appCtx,
            Dialog page,
            Item item,
            boolean darkMode,
            boolean vietnamese,
            MediaPlayer[] activePlayer,
            String[] playingKey,
            int[] playToken,
            boolean[] playerPaused,
            int[] playbackSpeedPct,
            Runnable[] tickerRef,
            Runnable stopTicker,
            Runnable refresh
    ) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 10));
        bg.setColor(darkMode ? 0xFF141B29 : 0xFFEFF5FF);
        bg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF283B5E : 0xFFC8DCFF);
        bar.setBackground(bg);
        bar.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 8),
            ZaloUi.px(context, 10), ZaloUi.px(context, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(context, 9);
        bar.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView timeView = new TextView(context);
        timeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        timeView.setTypeface(Typeface.DEFAULT_BOLD);
        timeView.setTextColor(darkMode ? 0xFF93C5FD : 0xFF0052CC);
        top.addView(timeView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView pauseBtn = pillButton(context,
            playerPaused[0] ? (vietnamese ? "▶ Tiếp" : "▶ Resume") : (vietnamese ? "⏸ Tạm dừng" : "⏸ Pause"),
            darkMode ? 0xFF1E3254 : 0xFFDCEBFF,
            darkMode ? 0xFF93C5FD : 0xFF0052CC);
        pauseBtn.setOnClickListener(v -> {
            MediaPlayer mp = activePlayer[0];
            if (mp == null) return;
            try {
                if (playerPaused[0]) {
                    applyPlaybackSpeed(mp, playbackSpeedPct[0]);
                    mp.start();
                    playerPaused[0] = false;
                } else if (mp.isPlaying()) {
                    mp.pause();
                    playerPaused[0] = true;
                }
                refresh.run();
            } catch (RuntimeException ignored) { }
        });
        top.addView(pauseBtn);

        TextView speedBtn = pillButton(context,
            CallRecordingIndex.formatSpeedPct(playbackSpeedPct[0]),
            darkMode ? 0xFF1D6CE0 : 0xFF0068FF, 0xFFFFFFFF);
        ((LinearLayout.LayoutParams) speedBtn.getLayoutParams()).setMarginEnd(0);
        speedBtn.setOnClickListener(v -> {
            int nextPct = CallRecordingIndex.nextPlaybackSpeedPct(playbackSpeedPct[0]);
            playbackSpeedPct[0] = nextPct;
            ZaxorPrefs.of(appCtx).edit().putInt(ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT, nextPct).apply();
            speedBtn.setText(CallRecordingIndex.formatSpeedPct(nextPct));
            MediaPlayer mp = activePlayer[0];
            if (mp != null) {
                applyPlaybackSpeed(mp, nextPct);
            }
        });
        top.addView(speedBtn);
        bar.addView(top);

        SeekBar seekBar = new SeekBar(context);
        seekBar.setTag("zaxor-rec-seekbar");
        int initialDur = (int) Math.max(1L, item.durationMs);
        int initialPos = 0;
        try {
            MediaPlayer mp = activePlayer[0];
            if (mp != null) {
                int d = mp.getDuration();
                if (d > 0) initialDur = d;
                int p = mp.getCurrentPosition();
                if (p >= 0) initialPos = Math.min(p, initialDur);
            }
        } catch (RuntimeException ignored) { }
        seekBar.setMax(initialDur);
        seekBar.setProgress(initialPos);
        timeView.setText(formatDuration(initialPos) + " / " + formatDuration(initialDur));

        final boolean[] dragging = { false };
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    timeView.setText(formatDuration(progress) + " / " + formatDuration(sb.getMax()));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
                dragging[0] = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                dragging[0] = false;
                MediaPlayer mp = activePlayer[0];
                if (mp != null) {
                    try {
                        mp.seekTo(sb.getProgress());
                    } catch (RuntimeException ignored) { }
                }
            }
        });
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seekLp.topMargin = ZaloUi.px(context, 4);
        bar.addView(seekBar, seekLp);

        final String expectedKey = item.uniqueKey();
        final int expectedToken = playToken[0];
        if (!playerPaused[0]) {
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    if (!page.isShowing() || expectedToken != playToken[0]
                            || !expectedKey.equals(playingKey[0]) || playerPaused[0]) {
                        return;
                    }
                    MediaPlayer mp = activePlayer[0];
                    if (mp == null) return;
                    try {
                        int dur = mp.getDuration();
                        int pos = mp.getCurrentPosition();
                        if (dur > 0 && seekBar.getMax() != dur) seekBar.setMax(dur);
                        if (!dragging[0] && pos >= 0) {
                            seekBar.setProgress(Math.min(pos, seekBar.getMax()));
                            timeView.setText(formatDuration(pos) + " / " + formatDuration(seekBar.getMax()));
                        }
                        if (mp.isPlaying()) {
                            MAIN.postDelayed(this, 250L);
                        }
                    } catch (RuntimeException ignored) { }
                }
            };
            stopTicker.run();
            tickerRef[0] = tick;
            MAIN.postDelayed(tick, 250L);
        }
        return bar;
    }

    private static void applyPlaybackSpeed(MediaPlayer mp, int speedPct) {
        if (mp == null) return;
        try {
            float speed = CallRecordingIndex.sanitizePlaybackSpeedPct(speedPct) / 100.0f;
            PlaybackParams params = mp.getPlaybackParams();
            if (params == null) params = new PlaybackParams();
            params.setSpeed(speed);
            mp.setPlaybackParams(params);
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "playback speed unsupported on codec", failure);
        }
    }

    private static int[] tagBadgeColors(String tag, boolean darkMode) {
        if (CallRecordingIndex.TAG_IMPORTANT.equals(tag)) {
            return new int[] { darkMode ? 0xFF422814 : 0xFFFFF3E0, darkMode ? 0xFFFBBF24 : 0xFFB45309 };
        }
        if (CallRecordingIndex.TAG_WORK.equals(tag)) {
            return new int[] { darkMode ? 0xFF172E4A : 0xFFE6F2FF, darkMode ? 0xFF60A5FA : 0xFF1D4ED8 };
        }
        if (CallRecordingIndex.TAG_CLIENT.equals(tag)) {
            return new int[] { darkMode ? 0xFF123632 : 0xFFE6FAF7, darkMode ? 0xFF2DD4BF : 0xFF0F766E };
        }
        if (CallRecordingIndex.TAG_FAMILY.equals(tag)) {
            return new int[] { darkMode ? 0xFF3E1C2E : 0xFFFCE7F3, darkMode ? 0xFFF472B6 : 0xFFBE185D };
        }
        return new int[] { darkMode ? 0xFF3B2418 : 0xFFFFEFE6, darkMode ? 0xFFFB923C : 0xFFC2410C };
    }

    private static void showNoteAndTagDialog(
            Context context,
            Context appCtx,
            Item item,
            boolean darkMode,
            boolean vietnamese,
            ItemConsumer onUpdated
    ) {
        int theme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(context, 16);
        body.setPadding(pad, ZaloUi.px(context, 10), pad, ZaloUi.px(context, 6));

        TextView tagHdr = new TextView(context);
        tagHdr.setText(vietnamese ? "Chọn nhãn phân loại:" : "Select tag:");
        tagHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tagHdr.setTypeface(Typeface.DEFAULT_BOLD);
        tagHdr.setTextColor(ZaloUi.secondaryText(darkMode));
        body.addView(tagHdr);

        String[] choices = {
            CallRecordingIndex.TAG_ALL,
            CallRecordingIndex.TAG_IMPORTANT,
            CallRecordingIndex.TAG_WORK,
            CallRecordingIndex.TAG_CLIENT,
            CallRecordingIndex.TAG_FAMILY,
            CallRecordingIndex.TAG_CALLBACK
        };
        final String[] pickedTag = { item.tag };
        TextView[] tagBtns = new TextView[choices.length];

        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, ZaloUi.px(context, 8), 0, ZaloUi.px(context, 12));
        Runnable styleTagBtns = () -> {
            for (int i = 0; i < choices.length; i++) {
                styleFilterChip(context, tagBtns[i], choices[i].equals(pickedTag[0]), darkMode,
                    CallRecordingIndex.DIRECTION_ALL);
            }
        };
        for (int i = 0; i < choices.length; i++) {
            final String c = choices[i];
            String label = c.isEmpty() ? (vietnamese ? "Không nhãn" : "None")
                : CallRecordingIndex.tagLabel(c, vietnamese);
            TextView chip = makeFilterChip(context, label, c.equals(pickedTag[0]), darkMode,
                CallRecordingIndex.DIRECTION_ALL);
            chip.setOnClickListener(v -> {
                pickedTag[0] = c;
                styleTagBtns.run();
            });
            tagBtns[i] = chip;
            row.addView(chip);
        }
        scroll.addView(row);
        body.addView(scroll);

        EditText noteInput = new EditText(context);
        noteInput.setHint(vietnamese ? "Nhập ghi chú cho cuộc gọi này (vd: chốt đơn, hẹn gọi lại...)"
            : "Add a memo note for this call recording...");
        noteInput.setText(item.note);
        noteInput.setMinLines(2);
        noteInput.setMaxLines(5);
        noteInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(CallRecordingIndex.MAX_NOTE_LENGTH) });
        noteInput.setTextColor(ZaloUi.primaryText(context, darkMode));
        noteInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        body.addView(noteInput);

        new AlertDialog.Builder(context, theme)
            .setTitle(vietnamese ? "Ghi chú & Nhãn cuộc gọi" : "Call Note & Tag")
            .setView(body)
            .setPositiveButton(vietnamese ? "Lưu" : "Save", (dlg, which) -> {
                String newNote = noteInput.getText() == null ? "" : noteInput.getText().toString().trim();
                String newTag = pickedTag[0];
                CallRecordingIndex.updateMetadata(
                    appCtx,
                    item.uri,
                    item.file,
                    item.displayName,
                    item.convId,
                    item.peerName,
                    item.direction == CallRecordingIndex.DIRECTION_OUTGOING,
                    item.group,
                    item.video,
                    item.effectiveTimestampMs(),
                    item.durationMs,
                    item.sizeBytes,
                    newTag,
                    newNote
                );
                if (onUpdated != null) {
                    onUpdated.accept(item.withMetadata(newTag, newNote));
                }
            })
            .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
            .show();
    }

    private static TextView makeBadge(Context context, String label, int bgColor, int textColor) {
        TextView badge = new TextView(context);
        badge.setText(label);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(textColor);
        badge.setSingleLine(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 8));
        bg.setColor(bgColor);
        badge.setBackground(bg);
        badge.setPadding(ZaloUi.px(context, 7), ZaloUi.px(context, 3),
            ZaloUi.px(context, 7), ZaloUi.px(context, 3));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 6));
        badge.setLayoutParams(lp);
        return badge;
    }

    private static TextView pillButton(Context context, String label, int bgColor, int textColor) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        bg.setColor(bgColor);
        btn.setBackground(bg);
        btn.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 8));
        btn.setLayoutParams(lp);
        return btn;
    }

    private static void openVideoExternal(Context context, Item item, boolean vietnamese) {
        if (item.uri == null) {
            Toast.makeText(context, vietnamese ? "Không thể mở video này" : "Cannot open this video",
                Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(item.uri, "video/mp4");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (RuntimeException failure) {
            Toast.makeText(context, vietnamese ? "Không tìm thấy trình phát video" : "No video player found",
                Toast.LENGTH_SHORT).show();
        }
    }

    private static void shareItem(Context context, Item item, boolean vietnamese) {
        if (item.uri == null) {
            Toast.makeText(context, vietnamese ? "Không thể chia sẻ tệp này" : "Cannot share this file",
                Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(item.video ? "video/mp4" : "audio/*");
            intent.putExtra(Intent.EXTRA_STREAM, item.uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(intent, item.displayName);
            if (!(context instanceof Activity)) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
        } catch (RuntimeException failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "share failed", failure);
        }
    }

    /** Confined package-private delete: strictly restricted to MediaStore, chosen SAF tree, or app recording dirs. */
    static boolean deleteItem(Context context, Item item) {
        if (context == null || item == null) return false;
        boolean deleted = false;
        try {
            if (item.uri != null) {
                if (DocumentsContract.isDocumentUri(context, item.uri)) {
                    Uri tree = RecordingFolder.tree(context);
                    if (tree == null || !isSameSafTree(tree, item.uri)) return false;
                    deleted = DocumentsContract.deleteDocument(context.getContentResolver(), item.uri);
                } else if (isAllowedMediaStoreUri(item.uri)) {
                    deleted = context.getContentResolver().delete(item.uri, null, null) > 0;
                } else {
                    return false;
                }
            } else if (item.file != null) {
                if (!isConfinedRecordingFile(context, item.file)) return false;
                deleted = item.file.delete() || !item.file.exists();
            }
        } catch (RuntimeException | IOException failure) {
            ZaxorLog.w(Patch.CALL_RECORDING, TAG, "delete failed", failure);
        }
        if (deleted) {
            CallRecordingIndex.removeMatching(context, item.uri, item.file, item.displayName);
        }
        return deleted;
    }

    private static boolean isSameSafTree(Uri tree, Uri docUri) {
        String treeAuth = tree.getAuthority();
        String docAuth = docUri.getAuthority();
        if (treeAuth == null || !treeAuth.equals(docAuth)) return false;
        try {
            String expectedTreeId = DocumentsContract.getTreeDocumentId(tree);
            String actualTreeId = DocumentsContract.getTreeDocumentId(docUri);
            return expectedTreeId != null && expectedTreeId.equals(actualTreeId);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static boolean isAllowedMediaStoreUri(Uri uri) {
        if (!MediaStore.AUTHORITY.equals(uri.getAuthority())) return false;
        String path = uri.getPath();
        if (path == null) return false;
        return path.startsWith("/external/audio/media/") || path.startsWith("/external/video/media/");
    }

    private static boolean isConfinedRecordingFile(Context context, File file) throws IOException {
        File musicDir = recordingDir(context, Environment.DIRECTORY_MUSIC);
        File movieDir = recordingDir(context, Environment.DIRECTORY_MOVIES);
        return isDirectNonSymlinkChild(file, musicDir) || isDirectNonSymlinkChild(file, movieDir);
    }

    private static boolean isDirectNonSymlinkChild(File candidate, File allowedDir) throws IOException {
        if (candidate == null || allowedDir == null || !allowedDir.isDirectory()) return false;
        File canonDir = allowedDir.getCanonicalFile();
        File canonFile = candidate.getCanonicalFile();
        File canonParent = canonFile.getParentFile();
        if (canonParent == null || !canonParent.equals(canonDir)) return false;
        // Reject symlinks: a file whose logical path in canonDir resolves to a different canonical path.
        File expectedLogical = new File(canonDir, candidate.getName());
        return expectedLogical.getCanonicalFile().equals(expectedLogical)
            && canonFile.getName().equals(candidate.getName());
    }

    private static File recordingDir(Context context, String type) {
        File base = context.getExternalFilesDir(type);
        return base == null ? null : new File(base, RecordingSaver.FOLDER);
    }

    private static void releasePlayer(MediaPlayer[] holder) {
        MediaPlayer mp = holder[0];
        holder[0] = null;
        safeRelease(mp);
    }

    private static void safeRelease(MediaPlayer mp) {
        if (mp != null) {
            try { mp.stop(); } catch (RuntimeException ignored) { }
            try { mp.release(); } catch (RuntimeException ignored) { }
        }
    }

    /**
     * Merges live storage scan ({@link #scanRecordings}) with the per-account {@link CallRecordingIndex}
     * ledger, optionally filtering down to a single conversation {@code (filterConvId, filterTitle)}.
     */
    static List<Item> scanEnrichedRecordings(Context context, String filterConvId, String filterTitle) {
        List<Item> diskItems = scanRecordings(context, false);
        List<CallRecordingIndex.Entry> indexEntries = CallRecordingIndex.loadAll(context);
        boolean filtering = (filterConvId != null && !filterConvId.trim().isEmpty())
            || (filterTitle != null && !filterTitle.trim().isEmpty());

        Map<String, CallRecordingIndex.Entry> byUri = new LinkedHashMap<>();
        Map<String, CallRecordingIndex.Entry> byPath = new LinkedHashMap<>();
        Map<String, CallRecordingIndex.Entry> byName = new LinkedHashMap<>();
        for (CallRecordingIndex.Entry e : indexEntries) {
            if (!e.uriString.isEmpty()) byUri.put(e.uriString, e);
            if (!e.filePath.isEmpty()) byPath.put(e.filePath, e);
            if (!e.fileName.isEmpty() && !byName.containsKey(e.fileName)) byName.put(e.fileName, e);
        }

        Map<String, Item> merged = new LinkedHashMap<>();
        for (Item disk : diskItems) {
            CallRecordingIndex.Entry match = null;
            if (disk.uri != null) match = byUri.get(disk.uri.toString());
            if (match == null && disk.file != null) match = byPath.get(disk.file.getAbsolutePath());
            if (match == null && !disk.displayName.isEmpty()) match = byName.get(disk.displayName);

            Item enriched = match == null ? disk : new Item(
                disk.uri,
                disk.file,
                disk.displayName,
                disk.dateAddedMs,
                disk.durationMs > 0L ? disk.durationMs : match.durationMs,
                disk.sizeBytes > 0L ? disk.sizeBytes : match.sizeBytes,
                disk.video || match.video,
                match.convId,
                match.peerName,
                match.direction(),
                match.group,
                match.timestampMs > 0L ? match.timestampMs : disk.callTimestampMs,
                match.tag,
                match.note
            );
            if (!filtering || CallRecordingIndex.matchesConversation(
                    filterConvId, filterTitle, enriched.convId, enriched.peerName, enriched.displayName)) {
                merged.put(enriched.uniqueKey(), enriched);
            }
        }

        // Include indexed entries not yet returned by MediaStore (e.g., fresh save before MediaStore refresh)
        // only when their backing URI or file is genuinely readable.
        for (CallRecordingIndex.Entry e : indexEntries) {
            if (filtering && !CallRecordingIndex.matchesConversation(
                    filterConvId, filterTitle, e.convId, e.peerName, e.fileName)) {
                continue;
            }
            Uri uri = e.uriString.isEmpty() ? null : Uri.parse(e.uriString);
            File file = e.filePath.isEmpty() ? null : new File(e.filePath);
            String key = uri != null ? uri.toString() : (file != null ? file.getAbsolutePath() : e.fileName);
            if (merged.containsKey(key)) continue;
            boolean alreadyByName = false;
            for (Item existing : merged.values()) {
                if (existing.displayName.equals(e.fileName)) {
                    alreadyByName = true;
                    break;
                }
            }
            if (alreadyByName) continue;
            if (!isReadableTarget(context, uri, file)) continue;
            merged.put(key, new Item(
                uri, file, e.fileName, e.timestampMs, e.durationMs, e.sizeBytes,
                e.video, e.convId, e.peerName, e.direction(), e.group, e.timestampMs,
                e.tag, e.note));
        }

        List<Item> result = new ArrayList<>(merged.values());
        Collections.sort(result, (a, b) -> Long.compare(b.effectiveTimestampMs(), a.effectiveTimestampMs()));
        return result;
    }

    private static boolean isReadableTarget(Context context, Uri uri, File file) {
        if (file != null) return file.isFile() && file.canRead();
        if (uri == null || context == null) return false;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            return in != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Scans MediaStore (API 29+), app-private dirs (API 26-28), and any configured SAF folder. */
    public static List<Item> scanRecordings(Context context) {
        return scanRecordings(context, false);
    }

    static List<Item> scanRecordings(Context context, boolean ownedOnly) {
        List<Item> out = new ArrayList<>();
        if (context == null) return out;
        if (Build.VERSION.SDK_INT >= 29) {
            queryMediaStore(context, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                RecordingSaver.RELATIVE_PATH, false, ownedOnly, out);
            queryMediaStore(context, MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                RecordingSaver.VIDEO_RELATIVE_PATH, true, ownedOnly, out);
        } else {
            scanDirectory(recordingDir(context, Environment.DIRECTORY_MUSIC), false, out);
            scanDirectory(recordingDir(context, Environment.DIRECTORY_MOVIES), true, out);
        }
        Uri safTree = RecordingFolder.tree(context);
        if (safTree != null) {
            scanSafTree(context, safTree, ownedOnly, out);
        }
        Collections.sort(out, (a, b) -> Long.compare(b.effectiveTimestampMs(), a.effectiveTimestampMs()));
        return out;
    }

    private static void queryMediaStore(Context context, Uri collection, String relativePath,
            boolean video, boolean ownedOnly, List<Item> out) {
        String[] proj = {
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DURATION,
            MediaStore.MediaColumns.SIZE
        };
        String sel;
        String[] selArgs;
        if (ownedOnly) {
            // MediaStore.MediaColumns.OWNER_PACKAGE_NAME (API 29+)
            sel = "(" + MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR "
                + MediaStore.MediaColumns.RELATIVE_PATH + " = ?) AND owner_package_name = ?";
            selArgs = new String[] { relativePath, relativePath + "/", context.getPackageName() };
        } else {
            sel = MediaStore.MediaColumns.RELATIVE_PATH + " = ? OR "
                + MediaStore.MediaColumns.RELATIVE_PATH + " = ?";
            selArgs = new String[] { relativePath, relativePath + "/" };
        }
        try (Cursor c = context.getContentResolver().query(
                collection, proj, sel, selArgs, MediaStore.MediaColumns.DATE_ADDED + " DESC")) {
            if (c == null) return;
            while (c.moveToNext()) {
                long id = c.getLong(0);
                String name = c.getString(1);
                long dateSec = c.getLong(2);
                long duration = c.getLong(3);
                long size = c.getLong(4);
                Uri uri = ContentUris.withAppendedId(collection, id);
                out.add(new Item(uri, null, name, dateSec * 1000L, duration, size, video));
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "MediaStore scan failed", failure);
        }
    }

    private static void scanSafTree(Context context, Uri tree, boolean ownedOnly, List<Item> out) {
        try {
            String treeDocId = DocumentsContract.getTreeDocumentId(tree);
            Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, treeDocId);
            String[] proj = {
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            };
            try (Cursor c = context.getContentResolver().query(childrenUri, proj, null, null, null)) {
                if (c == null) return;
                while (c.moveToNext()) {
                    String docId = c.getString(0);
                    String name = c.getString(1);
                    long modifiedMs = c.getLong(2);
                    long size = c.getLong(3);
                    String mime = c.getString(4);
                    if (docId == null || name == null) continue;
                    if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) continue;
                    if (!isRecordingFilename(name, ownedOnly)) continue;
                    boolean video = (mime != null && mime.startsWith("video/"))
                        || name.toLowerCase(Locale.ROOT).endsWith(".mp4");
                    Uri docUri = DocumentsContract.buildDocumentUriUsingTree(tree, docId);
                    out.add(new Item(docUri, null, name, modifiedMs, 0L, size, video));
                }
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "SAF folder scan failed", failure);
        }
    }

    static boolean isRecordingFilename(String name, boolean strictOwnedPattern) {
        if (name == null || name.isEmpty()) return false;
        if (strictOwnedPattern) {
            return RECORDING_NAME_PATTERN.matcher(name).matches();
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".m4a") || lower.endsWith(".ogg")
            || lower.endsWith(".mp4") || lower.endsWith(".wav");
    }

    private static void scanDirectory(File dir, boolean video, List<Item> out) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (!f.isFile() || !isRecordingFilename(f.getName(), false)) continue;
            out.add(new Item(null, f, f.getName(), f.lastModified(), 0L, f.length(), video));
        }
    }
}
