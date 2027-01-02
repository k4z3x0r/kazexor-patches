/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.audiofx.LoudnessEnhancer;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Wave P (Wave 18) Parity &amp; Pro UX Engine for Messenger X0R.
 *
 * <p>Implements 21 independent, original utilities covering Chat Folders &amp; Tags,
 * Search Tab toggle, Bubble corner presets (Round / Square), Status Bar hiding,
 * Recent Themes ordering, Thicker composer cursor, Multi-Forward queue, Hide keyboard
 * after send, Keep emoticons as text, Send with effect, Send with Enter, Voice background
 * &amp; auto-next playback, Any-emoji Story reactions, Hide Add-people in calls, Hide Get
 * Started tip, Quiet Chat Heads notice, Message Request notifications, Facebook app link
 * routing, and Notification-to-Inbox routing. 100% Non-Root, Android API 26+.
 */
@SuppressWarnings("unused")
public final class MessengerWave18ParityHelpers {
    private static final String PREF_FOLDERS = "zaxor_msg_chat_folders_v1";
    private static final String PREF_TAGS = "zaxor_msg_chat_tags_v1";
    private static final String PREF_RECENT_THEMES = "zaxor_msg_recent_themes_v1";
    private static final String PREF_EFFECT = "zaxor_msg_send_effect_v1";
    private static final String PREF_BUBBLE_STYLE = "zaxor_msg_bubble_style_v1";

    public static final String BUBBLE_DEFAULT = "default";
    public static final String BUBBLE_ROUND = "round";
    public static final String BUBBLE_SQUARE = "square";

    public static final String EFFECT_NONE = "none";
    public static final String EFFECT_LOVE = "love";
    public static final String EFFECT_CELEBRATION = "celebration";
    public static final String EFFECT_FIRE = "fire";
    public static final String EFFECT_GIFT = "gift";

    private static final int MAX_RECENT_THEMES = 16;
    private static final int MAX_FORWARD_BATCH = 25;

    private static final Map<String, String> MEMORY_FOLDERS = new LinkedHashMap<>();
    private static final Map<String, String> MEMORY_TAGS = new LinkedHashMap<>();
    private static final List<String> MEMORY_RECENT_THEMES = new ArrayList<>();
    private static final List<String> FORWARD_QUEUE = new ArrayList<>();
    private static final List<String> VOICE_QUEUE = new ArrayList<>();
    private static final Map<EditText, Boolean> WIRED_COMPOSERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Boolean> WIRED_SCROLL_HIDERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, View> BEDTIME_VEILS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile LoudnessEnhancer activeCallEnhancer;
    private static volatile int callBoostGainMb = 800;

    private static volatile String activeEffect = EFFECT_LOVE;
    private static volatile String activeBubbleStyle = BUBBLE_ROUND;

    private static final Set<String> TEXT_EMOTICONS = Collections.unmodifiableSet(new HashSetOrList());

    private static final class HashSetOrList extends java.util.HashSet<String> {
        HashSetOrList() {
            add(":)");
            add(":-)");
            add(":(");
            add(":-(");
            add(":D");
            add(":-D");
            add(";)") ;
            add(";-)");
            add(":P");
            add(":-P");
            add(":O");
            add(":/");
            add("<3");
            add(":*");
            add("^_^");
            add("O.o");
        }
    }

    private MessengerWave18ParityHelpers() {
    }

    static void clearTestState() {
        synchronized (MEMORY_FOLDERS) {
            MEMORY_FOLDERS.clear();
        }
        synchronized (MEMORY_TAGS) {
            MEMORY_TAGS.clear();
        }
        synchronized (MEMORY_RECENT_THEMES) {
            MEMORY_RECENT_THEMES.clear();
        }
        synchronized (FORWARD_QUEUE) {
            FORWARD_QUEUE.clear();
        }
        synchronized (VOICE_QUEUE) {
            VOICE_QUEUE.clear();
        }
        activeEffect = EFFECT_LOVE;
        activeBubbleStyle = BUBBLE_ROUND;
        callBoostGainMb = 800;
    }

    // ── 22..25. Pro UX Upgrades (Call Boost, Scroll Hide KB, Confirm Media, Bedtime Veil) ─

    public static void setCallBoostGainMb(int gainMb) {
        callBoostGainMb = Math.max(0, Math.min(1500, gainMb));
    }

    public static int getCallBoostGainMb() {
        return callBoostGainMb;
    }

    public static void applyCallVolumeBoost(int audioSessionId) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_BOOST_CALL_VOLUME) || audioSessionId <= 0) {
            releaseCallVolumeBoost();
            return;
        }
        try {
            releaseCallVolumeBoost();
            LoudnessEnhancer le = new LoudnessEnhancer(audioSessionId);
            le.setTargetGain(callBoostGainMb);
            le.setEnabled(true);
            activeCallEnhancer = le;
        } catch (Throwable ignored) {
        }
    }

    public static void releaseCallVolumeBoost() {
        LoudnessEnhancer le = activeCallEnhancer;
        activeCallEnhancer = null;
        if (le != null) {
            try {
                le.setEnabled(false);
                le.release();
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean shouldConfirmMediaOrStickerSend(String mediaType) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CONFIRM_SEND_MEDIA)) return false;
        if (mediaType == null) return false;
        String lower = mediaType.trim().toLowerCase(Locale.ROOT);
        return lower.equals("photo") || lower.equals("video") || lower.equals("sticker")
                || lower.equals("gif") || lower.equals("file");
    }

    public static void applyBedtimeVeilPolicy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        boolean enable = MessengerSettings.isActive(MessengerPatchFeature.X0R_OLED_BEDTIME_VEIL);
        View existing = BEDTIME_VEILS.get(activity);
        if (!enable) {
            if (existing != null) {
                try {
                    decor.removeView(existing);
                } catch (Throwable ignored) {
                }
                BEDTIME_VEILS.remove(activity);
            }
            return;
        }
        if (existing != null && existing.getParent() == decor) return;
        try {
            View veil = new View(activity);
            veil.setClickable(false);
            veil.setFocusable(false);
            veil.setBackgroundColor(Color.argb(38, 255, 145, 45));
            decor.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            BEDTIME_VEILS.put(activity, veil);
        } catch (Throwable ignored) {
        }
    }

    public static void attachScrollHideKeyboard(final View scrollView) {
        if (scrollView == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_SCROLL_HIDE_KEYBOARD)) {
            return;
        }
        if (Boolean.TRUE.equals(WIRED_SCROLL_HIDERS.get(scrollView))) return;
        WIRED_SCROLL_HIDERS.put(scrollView, Boolean.TRUE);
        final float[] startY = { -1f };
        scrollView.setOnTouchListener((v, event) -> {
            if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SCROLL_HIDE_KEYBOARD)) return false;
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                startY[0] = event.getRawY();
            } else if (event.getAction() == MotionEvent.ACTION_MOVE && startY[0] >= 0f) {
                if (Math.abs(event.getRawY() - startY[0]) > 48f) {
                    startY[0] = -1f;
                    try {
                        InputMethodManager imm = (InputMethodManager) v.getContext()
                                .getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            return false;
        });
    }

    // ── 1 & 2. Chat Folders & Chat Tags ────────────────────────────────────

    public static void assignChatFolder(String threadId, String folderName) {
        if (threadId == null || threadId.trim().isEmpty()) return;
        String cleanThread = threadId.trim();
        String cleanFolder = folderName != null ? folderName.trim() : "";
        synchronized (MEMORY_FOLDERS) {
            if (cleanFolder.isEmpty()) {
                MEMORY_FOLDERS.remove(cleanThread);
            } else {
                MEMORY_FOLDERS.put(cleanThread, cleanFolder);
            }
        }
        persistMap(PREF_FOLDERS, MEMORY_FOLDERS);
    }

    public static String getChatFolder(String threadId) {
        if (threadId == null || threadId.trim().isEmpty()) return "";
        loadMapIfNeeded(PREF_FOLDERS, MEMORY_FOLDERS);
        synchronized (MEMORY_FOLDERS) {
            String val = MEMORY_FOLDERS.get(threadId.trim());
            return val != null ? val : "";
        }
    }

    public static List<String> listThreadsInFolder(String folderName) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CHAT_FOLDERS)
                || folderName == null || folderName.trim().isEmpty()) {
            return Collections.emptyList();
        }
        loadMapIfNeeded(PREF_FOLDERS, MEMORY_FOLDERS);
        String target = folderName.trim();
        List<String> out = new ArrayList<>();
        synchronized (MEMORY_FOLDERS) {
            for (Map.Entry<String, String> e : MEMORY_FOLDERS.entrySet()) {
                if (target.equalsIgnoreCase(e.getValue())) {
                    out.add(e.getKey());
                }
            }
        }
        return out;
    }

    public static void assignChatTag(String threadId, String tagLabel) {
        if (threadId == null || threadId.trim().isEmpty()) return;
        String cleanThread = threadId.trim();
        String cleanTag = tagLabel != null ? tagLabel.trim() : "";
        synchronized (MEMORY_TAGS) {
            if (cleanTag.isEmpty()) {
                MEMORY_TAGS.remove(cleanThread);
            } else {
                MEMORY_TAGS.put(cleanThread, cleanTag);
            }
        }
        persistMap(PREF_TAGS, MEMORY_TAGS);
    }

    public static String getChatTag(String threadId) {
        if (threadId == null || threadId.trim().isEmpty()) return "";
        loadMapIfNeeded(PREF_TAGS, MEMORY_TAGS);
        synchronized (MEMORY_TAGS) {
            String val = MEMORY_TAGS.get(threadId.trim());
            return val != null ? val : "";
        }
    }

    // ── 3. Show Search Tab ─────────────────────────────────────────────────

    public static boolean shouldShowSearchTab() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_SHOW_SEARCH_TAB);
    }

    // ── 4. Round / Square Chat Bubbles ─────────────────────────────────────

    public static void setBubbleCornerStyle(String style) {
        if (BUBBLE_ROUND.equalsIgnoreCase(style)) {
            activeBubbleStyle = BUBBLE_ROUND;
        } else if (BUBBLE_SQUARE.equalsIgnoreCase(style)) {
            activeBubbleStyle = BUBBLE_SQUARE;
        } else {
            activeBubbleStyle = BUBBLE_DEFAULT;
        }
        saveStringPref(PREF_BUBBLE_STYLE, activeBubbleStyle);
    }

    public static String getBubbleCornerStyle() {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_BUBBLE_CORNER_STYLE)) {
            return BUBBLE_DEFAULT;
        }
        return activeBubbleStyle;
    }

    public static float resolveBubbleRadiusDp(boolean isSmallTailCorner) {
        String style = getBubbleCornerStyle();
        if (BUBBLE_SQUARE.equals(style)) {
            return isSmallTailCorner ? 3f : 5f;
        }
        if (BUBBLE_ROUND.equals(style)) {
            return isSmallTailCorner ? 20f : 26f;
        }
        return isSmallTailCorner ? 6f : 18f;
    }

    // ── 5. Hide Status Bar ─────────────────────────────────────────────────

    @SuppressWarnings("deprecation")
    public static void applyStatusBarPolicy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        boolean hide = MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_STATUS_BAR);
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController ctrl = window.getInsetsController();
                if (ctrl != null) {
                    if (hide) {
                        ctrl.hide(WindowInsets.Type.statusBars());
                        ctrl.setSystemBarsBehavior(
                                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    } else {
                        ctrl.show(WindowInsets.Type.statusBars());
                    }
                }
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int vis = decor.getSystemUiVisibility();
                    if (hide) {
                        decor.setSystemUiVisibility(vis | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
                    } else {
                        decor.setSystemUiVisibility(vis & ~View.SYSTEM_UI_FLAG_FULLSCREEN);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 6. Recent Themes First ─────────────────────────────────────────────

    public static void recordRecentTheme(String themeId) {
        if (themeId == null || themeId.trim().isEmpty()) return;
        String clean = themeId.trim();
        synchronized (MEMORY_RECENT_THEMES) {
            MEMORY_RECENT_THEMES.remove(clean);
            MEMORY_RECENT_THEMES.add(0, clean);
            while (MEMORY_RECENT_THEMES.size() > MAX_RECENT_THEMES) {
                MEMORY_RECENT_THEMES.remove(MEMORY_RECENT_THEMES.size() - 1);
            }
        }
        saveRecentThemes();
    }

    public static List<String> sortThemesRecentFirst(List<String> allThemes) {
        if (allThemes == null || allThemes.isEmpty()) return Collections.emptyList();
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_RECENT_THEMES_FIRST)) {
            return new ArrayList<>(allThemes);
        }
        loadRecentThemesIfNeeded();
        List<String> ordered = new ArrayList<>(allThemes.size());
        Set<String> seen = new LinkedHashSet<>();
        synchronized (MEMORY_RECENT_THEMES) {
            for (String recent : MEMORY_RECENT_THEMES) {
                if (allThemes.contains(recent) && seen.add(recent)) {
                    ordered.add(recent);
                }
            }
        }
        for (String t : allThemes) {
            if (seen.add(t)) {
                ordered.add(t);
            }
        }
        return ordered;
    }

    // ── 7, 9, 10, 12. Composer Parity (Cursor, Hide KB, Emoticons, Enter) ─

    public static void applyComposerParity(final EditText editor) {
        if (editor == null) return;
        if (Boolean.TRUE.equals(WIRED_COMPOSERS.get(editor))) return;
        WIRED_COMPOSERS.put(editor, Boolean.TRUE);

        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_THICKER_CURSOR)) {
            applyThickerCursor(editor);
        }

        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_SEND_WITH_ENTER)) {
            try {
                editor.setImeOptions((editor.getImeOptions() & ~EditorInfo.IME_MASK_ACTION)
                        | EditorInfo.IME_ACTION_SEND);
                editor.setOnKeyListener((v, keyCode, event) -> {
                    if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SEND_WITH_ENTER)) {
                        return false;
                    }
                    if (keyCode == KeyEvent.KEYCODE_ENTER && event != null
                            && event.getAction() == KeyEvent.ACTION_DOWN
                            && !event.isShiftPressed()) {
                        return triggerSendOrHideKeyboard(editor);
                    }
                    return false;
                });
            } catch (Throwable ignored) {
            }
        }

        editor.addTextChangedListener(new TextWatcher() {
            private boolean selfEdit;

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (selfEdit || s == null) return;
                if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_KEEP_EMOTICONS_AS_TEXT)) return;
                String raw = s.toString();
                String guarded = preserveTypedEmoticons(raw);
                if (!guarded.equals(raw)) {
                    selfEdit = true;
                    try {
                        s.replace(0, s.length(), guarded);
                    } finally {
                        selfEdit = false;
                    }
                }
            }
        });
    }

    private static void applyThickerCursor(EditText editor) {
        if (Build.VERSION.SDK_INT < 29) return;
        try {
            float density = editor.getResources().getDisplayMetrics().density;
            int widthPx = Math.max(4, Math.round(3.5f * density));
            GradientDrawable cursor = new GradientDrawable();
            cursor.setShape(GradientDrawable.RECTANGLE);
            cursor.setSize(widthPx, -1);
            cursor.setColor(Color.parseColor("#0A84FF"));
            editor.setTextCursorDrawable(cursor);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Inserts a non-visible Word Joiner ({@code \u2060}) inside recognized ASCII emoticons
     * so Messenger's auto-emoji parser leaves them as plain typed text.
     */
    public static String preserveTypedEmoticons(String input) {
        if (input == null || input.isEmpty()) return "";
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_KEEP_EMOTICONS_AS_TEXT)) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length() + 4);
        int i = 0;
        int len = input.length();
        while (i < len) {
            boolean matched = false;
            for (String emo : TEXT_EMOTICONS) {
                int elen = emo.length();
                if (i + elen <= len && input.regionMatches(i, emo, 0, elen)) {
                    boolean leftOk = (i == 0 || Character.isWhitespace(input.charAt(i - 1)));
                    boolean rightOk = (i + elen == len || Character.isWhitespace(input.charAt(i + elen)));
                    if (leftOk && rightOk && elen >= 2) {
                        sb.append(emo.charAt(0)).append('\u2060').append(emo.substring(1));
                        i += elen;
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched) {
                sb.append(input.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    public static void hideKeyboardAfterSendIfEnabled(View anchor) {
        if (anchor == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_KEYBOARD_AFTER_SEND)) {
            return;
        }
        try {
            InputMethodManager imm = (InputMethodManager) anchor.getContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(anchor.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean triggerSendOrHideKeyboard(EditText editor) {
        View root = editor.getRootView();
        if (root instanceof ViewGroup) {
            View sendBtn = findSendButton((ViewGroup) root);
            if (sendBtn != null && sendBtn.isEnabled()) {
                sendBtn.performClick();
                hideKeyboardAfterSendIfEnabled(editor);
                return true;
            }
        }
        return false;
    }

    private static View findSendButton(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            CharSequence cd = child.getContentDescription();
            if (cd != null) {
                String lower = cd.toString().toLowerCase(Locale.ROOT);
                if (lower.equals("send") || lower.equals("gửi") || lower.contains("send message")) {
                    return child;
                }
            }
            if (child instanceof ViewGroup) {
                View found = findSendButton((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ── 8. Forward Several Messages ────────────────────────────────────────

    public static boolean toggleForwardBatchSelection(String messageId) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_FORWARD_SEVERAL)
                || messageId == null || messageId.trim().isEmpty()) {
            return false;
        }
        String clean = messageId.trim();
        synchronized (FORWARD_QUEUE) {
            if (FORWARD_QUEUE.contains(clean)) {
                FORWARD_QUEUE.remove(clean);
                return false;
            }
            if (FORWARD_QUEUE.size() >= MAX_FORWARD_BATCH) {
                return false;
            }
            FORWARD_QUEUE.add(clean);
            return true;
        }
    }

    public static List<String> consumeForwardBatch() {
        synchronized (FORWARD_QUEUE) {
            List<String> copy = new ArrayList<>(FORWARD_QUEUE);
            FORWARD_QUEUE.clear();
            return copy;
        }
    }

    public static int getForwardBatchCount() {
        synchronized (FORWARD_QUEUE) {
            return FORWARD_QUEUE.size();
        }
    }

    // ── 11. Send Every Message With an Effect ──────────────────────────────

    public static void setDefaultSendEffect(String effect) {
        if (effect == null || effect.trim().isEmpty()) {
            activeEffect = EFFECT_NONE;
        } else {
            activeEffect = effect.trim().toLowerCase(Locale.ROOT);
        }
        saveStringPref(PREF_EFFECT, activeEffect);
    }

    public static String resolveOutgoingMessageEffect(String existingEffect) {
        if (existingEffect != null && !existingEffect.isEmpty()) return existingEffect;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SEND_WITH_EFFECT)) return "";
        return EFFECT_NONE.equals(activeEffect) ? "" : activeEffect;
    }

    // ── 13 & 14. Keep Voice Playing & Play Next Voice ──────────────────────

    public static boolean shouldKeepVoicePlayingInBackground() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_KEEP_VOICE_PLAYING);
    }

    public static void enqueueVoiceUri(String uri) {
        if (uri == null || uri.trim().isEmpty()) return;
        String clean = uri.trim();
        synchronized (VOICE_QUEUE) {
            if (!VOICE_QUEUE.contains(clean)) {
                VOICE_QUEUE.add(clean);
            }
        }
    }

    public static String resolveNextVoiceUri(String currentUri) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_PLAY_NEXT_VOICE) || currentUri == null) {
            return "";
        }
        synchronized (VOICE_QUEUE) {
            int idx = VOICE_QUEUE.indexOf(currentUri.trim());
            if (idx >= 0 && idx + 1 < VOICE_QUEUE.size()) {
                return VOICE_QUEUE.get(idx + 1);
            }
        }
        return "";
    }

    // ── 15. React to Stories With Any Emoji ────────────────────────────────

    public static boolean isAnyEmojiStoryReactionEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_REACT_STORY_ANY_EMOJI);
    }

    // ── 16 & 17. Hide Add People in Calls & Hide Get Started Tip ───────────

    public static boolean shouldHideAddPeopleInCalls() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_ADD_PEOPLE_IN_CALLS);
    }

    public static boolean shouldHideGetStartedTip() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_GET_STARTED_TIP);
    }

    public static void applyActivityViewParity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null || w.getDecorView() == null) return;
        String cls = activity.getClass().getName();
        boolean isCall = cls.contains("InCallActivity");
        boolean hideAddPeople = isCall && shouldHideAddPeopleInCalls();
        boolean hideGetStarted = !isCall && shouldHideGetStartedTip();
        boolean wireComposer = !isCall && (MessengerSettings.isActive(MessengerPatchFeature.X0R_THICKER_CURSOR)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_SEND_WITH_ENTER)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_KEEP_EMOTICONS_AS_TEXT));
        boolean scrollHideKb = !isCall && MessengerSettings.isActive(MessengerPatchFeature.X0R_SCROLL_HIDE_KEYBOARD);
        if (!hideAddPeople && !hideGetStarted && !wireComposer && !scrollHideKb) return;
        traverseAndApplyParity(w.getDecorView(), hideAddPeople, hideGetStarted, wireComposer, scrollHideKb);
    }

    private static void traverseAndApplyParity(
            View view, boolean hideAddPeople, boolean hideGetStarted, boolean wireComposer, boolean scrollHideKb) {
        if (view == null) return;
        if (wireComposer && view instanceof EditText) {
            applyComposerParity((EditText) view);
        }
        if (scrollHideKb && view.canScrollVertically(-1) && view instanceof ViewGroup) {
            attachScrollHideKeyboard(view);
        }
        if (hideAddPeople) {
            CharSequence cd = view.getContentDescription();
            String label = cd != null ? cd.toString().toLowerCase(Locale.ROOT) : "";
            if (view instanceof TextView && label.isEmpty()) {
                CharSequence t = ((TextView) view).getText();
                if (t != null) label = t.toString().toLowerCase(Locale.ROOT);
            }
            if (label.contains("add people") || label.contains("thêm người")) {
                view.setVisibility(View.GONE);
            }
        }
        if (hideGetStarted && view instanceof TextView) {
            CharSequence t = ((TextView) view).getText();
            String lower = t != null ? t.toString().trim().toLowerCase(Locale.ROOT) : "";
            if (lower.equals("get started") || lower.equals("bắt đầu")) {
                View parent = view.getParent() instanceof View ? (View) view.getParent() : view;
                parent.setVisibility(View.GONE);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                traverseAndApplyParity(vg.getChildAt(i), hideAddPeople, hideGetStarted, wireComposer, scrollHideKb);
            }
        }
    }

    // ── 18, 19, 20, 21. Notifications & Facebook App Link Routing ──────────

    public static boolean shouldSuppressChatHeadsNotice(String title, String body) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_QUIET_CHAT_HEADS_NOTICE)) return false;
        String combined = ((title != null ? title : "") + " " + (body != null ? body : ""))
                .toLowerCase(Locale.ROOT);
        return combined.contains("chat heads") || combined.contains("bong bóng chat");
    }

    public static boolean shouldNotifyMessageRequest() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_NOTIFY_MESSAGE_REQUESTS);
    }

    public static boolean shouldOpenNotifToChatList() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_OPEN_CHAT_LIST_FROM_NOTIF);
    }

    /**
     * When {@link MessengerPatchFeature#X0R_OPEN_CHAT_LIST_FROM_NOTIF} is active, strips
     * notification thread-jump extras from {@code MainActivity} launch intents so tapping
     * a notification lands on the main chat list instead of jumping straight into a thread.
     */
    public static void stripNotificationThreadExtrasIfEnabled(Activity activity) {
        if (activity == null || !shouldOpenNotifToChatList()) return;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return;
            boolean fromNotif = intent.getBooleanExtra("from_notification", false)
                    || intent.hasExtra("notif_type")
                    || intent.hasExtra("notification_type");
            if (!fromNotif) return;
            intent.removeExtra("thread_key");
            intent.removeExtra("thread_id");
            intent.removeExtra("thread_key_for_notif");
        } catch (Throwable ignored) {
        }
    }

    /**
     * Routes {@code facebook.com}/{@code fb.com} URLs directly to the installed Facebook app
     * when {@link MessengerPatchFeature#X0R_OPEN_FB_LINKS_IN_FB_APP} is active.
     */
    public static Intent resolveFacebookAppIntent(Context ctx, String rawUrl) {
        if (ctx == null || rawUrl == null || rawUrl.isEmpty()) return null;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_OPEN_FB_LINKS_IN_FB_APP)) return null;
        if (!isFacebookWebUrl(rawUrl)) return null;
        try {
            PackageManager pm = ctx.getPackageManager();
            pm.getPackageInfo("com.facebook.katana", 0);
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl));
            i.setPackage("com.facebook.katana");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return i;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isFacebookWebUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        try {
            java.net.URI uri = java.net.URI.create(rawUrl.trim());
            String host = uri.getHost();
            if (host == null) return false;
            String h = host.toLowerCase(Locale.ROOT);
            return h.equals("facebook.com") || h.endsWith(".facebook.com")
                    || h.equals("fb.com") || h.endsWith(".fb.com")
                    || h.equals("fb.watch");
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── Persistence helpers ────────────────────────────────────────────────

    private static void persistMap(String prefName, Map<String, String> map) {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        try {
            JSONObject obj = new JSONObject();
            synchronized (map) {
                for (Map.Entry<String, String> e : map.entrySet()) {
                    obj.put(e.getKey(), e.getValue());
                }
            }
            ctx.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                    .edit().putString("data", obj.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void loadMapIfNeeded(String prefName, Map<String, String> map) {
        synchronized (map) {
            if (!map.isEmpty()) return;
        }
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(prefName, Context.MODE_PRIVATE);
            String raw = sp.getString("data", "");
            if (raw == null || raw.isEmpty()) return;
            JSONObject obj = new JSONObject(raw);
            synchronized (map) {
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String v = obj.optString(k, "");
                    if (!v.isEmpty()) map.put(k, v);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void saveRecentThemes() {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        try {
            JSONArray arr = new JSONArray();
            synchronized (MEMORY_RECENT_THEMES) {
                for (String s : MEMORY_RECENT_THEMES) arr.put(s);
            }
            ctx.getSharedPreferences(PREF_RECENT_THEMES, Context.MODE_PRIVATE)
                    .edit().putString("list", arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void loadRecentThemesIfNeeded() {
        synchronized (MEMORY_RECENT_THEMES) {
            if (!MEMORY_RECENT_THEMES.isEmpty()) return;
        }
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        try {
            String raw = ctx.getSharedPreferences(PREF_RECENT_THEMES, Context.MODE_PRIVATE)
                    .getString("list", "");
            if (raw == null || raw.isEmpty()) return;
            JSONArray arr = new JSONArray(raw);
            synchronized (MEMORY_RECENT_THEMES) {
                for (int i = 0; i < arr.length(); i++) {
                    String val = arr.optString(i, "");
                    if (!val.isEmpty() && !MEMORY_RECENT_THEMES.contains(val)) {
                        MEMORY_RECENT_THEMES.add(val);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void saveStringPref(String prefName, String val) {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                    .edit().putString("val", val).apply();
        } catch (Throwable ignored) {
        }
    }
}
