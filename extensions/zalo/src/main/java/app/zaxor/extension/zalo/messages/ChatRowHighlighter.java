/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Independent Aurora-styled chat row highlighter.
 * Lets the user long-press any conversation in the inbox to toggle a soft
 * Aurora highlight accent and left-edge indicator bar without altering unread state.
 */
public final class ChatRowHighlighter {
    private static final String TAG = "ChatRowHighlighter";
    private static final int MENU_ITEM_ID = 0x7a78_0301;
    private static final Paint FILL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BAR_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static volatile boolean menuRegistered;

    static {
        FILL_PAINT.setStyle(Paint.Style.FILL);
        BAR_PAINT.setStyle(Paint.Style.FILL);
    }

    private ChatRowHighlighter() { }

    public static boolean isFeatureEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_HIGHLIGHT_ENABLED, true);
    }

    public static Set<String> getHighlightedIds(Context context) {
        if (context == null) return Collections.emptySet();
        Set<String> stored = ZaxorPrefs.of(context).getStringSet(ZaxorPrefs.CHAT_HIGHLIGHT_IDS, null);
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    public static boolean isHighlighted(Context context, String convId) {
        if (convId == null || convId.isEmpty() || !isFeatureEnabled(context)) return false;
        return getHighlightedIds(context).contains(convId);
    }

    public static boolean toggleHighlight(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        Set<String> current = getHighlightedIds(context);
        boolean nowHighlighted;
        if (current.contains(convId)) {
            current.remove(convId);
            nowHighlighted = false;
        } else {
            current.add(convId);
            nowHighlighted = true;
        }
        ZaxorPrefs.of(context).edit().putStringSet(ZaxorPrefs.CHAT_HIGHLIGHT_IDS, current).apply();
        return nowHighlighted;
    }

    public static void registerMenu() {
        if (menuRegistered) return;
        menuRegistered = true;
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                Context ctx = context != null ? context : ZaloEnv.appContext(Patch.HIGHLIGHT_CHATS);
                if (convId == null || convId.isEmpty() || !isFeatureEnabled(ctx)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.HIGHLIGHT_CHATS, ctx);
                boolean active = isHighlighted(ctx, convId);
                String label = active
                    ? (vi ? "Bỏ đánh dấu nổi bật" : "Remove highlight")
                    : (vi ? "Đánh dấu nổi bật (Aurora)" : "Highlight chat (Aurora)");
                Drawable icon = ZaloUi.zdsIcon(ctx, "star", isDarkUi(ctx));
                try {
                    Object item = ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, label);
                    if (item != null) items.add(item);
                } catch (Throwable err) {
                    ZaxorLog.swallowedOnce(Patch.HIGHLIGHT_CHATS, TAG, "createItem failed", err);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_ID) return false;
                toggleHighlight(context, convId);
                return true;
            }
        });
    }

    public static void onBindRow(View rowView, Object rowModel) {
        if (rowView == null || rowModel == null) return;
        try {
            String convId = extractConvIdFromModel(rowModel);
            rowView.setTag(MENU_ITEM_ID, (convId != null && !convId.isEmpty()) ? convId : null);
        } catch (Throwable err) {
            ZaxorLog.swallowedOnce(Patch.HIGHLIGHT_CHATS, TAG, "onBindRow failed", err);
        }
    }

    public static void drawHighlightOverlay(View rowView, Canvas canvas) {
        if (rowView == null || canvas == null) return;
        try {
            Object tag = rowView.getTag(MENU_ITEM_ID);
            if (!(tag instanceof String)) return;
            String convId = (String) tag;
            Context context = rowView.getContext();
            if (!isHighlighted(context, convId)) return;

            boolean dark = isDarkUi(context);
            FILL_PAINT.setColor(dark ? 0x1F38BDF8 : 0x140068FF);
            BAR_PAINT.setColor(dark ? 0xFF38BDF8 : 0xFF0068FF);

            int w = rowView.getWidth();
            int h = rowView.getHeight();
            if (w <= 0 || h <= 0) return;

            float padV = ZaloUi.px(context, 3);
            float barW = ZaloUi.px(context, 3);
            float radius = ZaloUi.px(context, 8);
            RectF bg = new RectF(0, padV, w, h - padV);
            canvas.drawRoundRect(bg, radius, radius, FILL_PAINT);
            RectF bar = new RectF(0, padV + radius * 0.5f, barW, h - padV - radius * 0.5f);
            canvas.drawRoundRect(bar, barW * 0.5f, barW * 0.5f, BAR_PAINT);
        } catch (Throwable err) {
            ZaxorLog.swallowedOnce(Patch.HIGHLIGHT_CHATS, TAG, "drawHighlightOverlay failed", err);
        }
    }

    private static boolean isDarkUi(Context context) {
        if (context == null) return false;
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static String extractConvIdFromModel(Object rowModel) {
        if (rowModel == null) return null;
        for (Method m : rowModel.getClass().getMethods()) {
            if (m.getParameterCount() == 0 && "com.zing.zalo.data.chat.model.tabmessage.Conversation".equals(m.getReturnType().getName())) {
                try {
                    Object conv = m.invoke(rowModel);
                    if (conv != null) {
                        Field b = ZaloReflectCache.findField(conv.getClass(), "b");
                        Object val = b != null ? b.get(conv) : null;
                        if (val instanceof String) return (String) val;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }
}
