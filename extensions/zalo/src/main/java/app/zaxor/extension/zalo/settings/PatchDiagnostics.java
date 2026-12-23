/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Build;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import java.util.ArrayList;
import java.util.List;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Reads component IDs and in-process breadcrumbs only. Never displays build option values. */
final class PatchDiagnostics {
    enum State { ABSENT, UNAVAILABLE, DISABLED, OBSERVED, APPLIED }

    static State state(boolean applied, boolean connected, boolean disabled, boolean observed) {
        if (!applied) return State.ABSENT;
        if (!connected) return State.UNAVAILABLE;
        if (disabled) return State.DISABLED;
        return observed ? State.OBSERVED : State.APPLIED;
    }

    private static String caption(Activity a, State status) {
        return switch (status) {
            case ABSENT -> label(a, "Not registered", "Chưa đăng ký");
            case UNAVAILABLE -> label(a, "Runtime path unavailable", "Chưa nối chức năng");
            case DISABLED -> label(a, "Disabled", "Đã tắt");
            case OBSERVED -> label(a, "Hook observed, outcome unverified", "Đã chạy mã, chưa xác minh kết quả");
            case APPLIED -> label(a, "Applied, untested", "Đã vá, chưa thử");
        };
    }

    static void show(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || !ZaxorLog.isAvailable()) return;
        List<String> rows = new ArrayList<>();
        rows.add(label(a, "Internal components can be shared by multiple selections. This session only.",
            "Nhiều bản vá có thể dùng chung thành phần. Chỉ ghi nhận phiên này."));
        if (ZaxorPrefs.isMasterPaused(a)) rows.add(label(a, "Master pause enabled", "Đang tạm dừng chung"));
        for (Patch patch : Patch.values()) {
            if (patch == Patch.CORE) continue;
            boolean connected = (patch != Patch.VOICE_NOTE_DSP || app.zaxor.extension.zalo.chat.MessageMenuRegistry.isVoiceNotePatchApplied())
                && (patch != Patch.HIDDEN_CHAT_SHIELD || Wave901.installed("message-bookmarks"));
            boolean disabled = switch (patch) {
                case VOICE_NOTE_DSP -> !app.zaxor.extension.zalo.voice.ZaloVoiceDspStudio.isEnabled(a);
                case HIDDEN_CHAT_SHIELD -> !app.zaxor.extension.zalo.passcode.ZaloHiddenChatShield.isEnabled(a);
                case CALL_AUTOMATION -> !ZaxorPrefs.bool(a, ZaxorPrefs.CALL_AUTOMATION_ENABLED, false)
                    || !ZaxorPrefs.bool(a, ZaxorPrefs.CALL_RECORDING_AUTO, false);
                case SCHEDULED_MESSAGES -> !app.zaxor.extension.zalo.chat.ZaloScheduledMessages.isEnabled(a);
                case MEDIA_AUTO_PURGE -> !app.zaxor.extension.zalo.media.ZaloMediaAutoPurge.isEnabled(a);
                default -> false;
            };
            State status = state(Wave901.installed(patch.id), connected, disabled, ZaxorLog.observed(patch));
            rows.add(patch.id + "\n" + caption(a, status));
        }
        new AlertDialog.Builder(a).setTitle("Morphe " + ZaxorBuildInfo.version() + " · API " + Build.VERSION.SDK_INT)
            .setItems(rows.toArray(new String[0]), null).setPositiveButton(android.R.string.ok, null).show();
    }
}
