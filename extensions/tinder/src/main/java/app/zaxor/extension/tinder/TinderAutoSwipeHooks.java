// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.tinder;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Long-press LikeButton (or toggle via TinderControlHub) for turbo auto-swiping with micro-jitter.
 */
public final class TinderAutoSwipeHooks {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile int sBaseIntervalMs = 150;
    private static volatile boolean sRunning = false;
    private static WeakReference<View> sActiveButton = new WeakReference<>(null);

    private static final Runnable SWIPE_TICK = new Runnable() {
        @Override
        public void run() {
            if (!sRunning) {
                return;
            }
            View btn = sActiveButton.get();
            if (btn == null || !btn.isAttachedToWindow()) {
                sRunning = false;
                return;
            }
            if (btn.isShown() && btn.isEnabled() && btn.hasWindowFocus()) {
                btn.performClick();
            }
            int jitter = ThreadLocalRandom.current().nextInt(30, 91);
            MAIN_HANDLER.postDelayed(this, sBaseIntervalMs + jitter);
        }
    };

    private TinderAutoSwipeHooks() {
    }

    public static int getIntervalMs() {
        return sBaseIntervalMs;
    }

    public static void setIntervalMs(int intervalMs) {
        sBaseIntervalMs = Math.max(80, Math.min(intervalMs, 2000));
    }

    public static boolean isRunning() {
        return sRunning;
    }

    public static void setRunning(boolean running) {
        sRunning = running;
        MAIN_HANDLER.removeCallbacks(SWIPE_TICK);
        View btn = sActiveButton.get();
        if (running && btn != null && btn.isAttachedToWindow()) {
            MAIN_HANDLER.postDelayed(SWIPE_TICK, 120L);
        }
    }

    public static void attachLikeButton(final View likeButton) {
        if (likeButton == null) {
            return;
        }
        sActiveButton = new WeakReference<>(likeButton);
        likeButton.setLongClickable(true);
        likeButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                toggle(v);
                return true;
            }
        });
        if (sRunning) {
            MAIN_HANDLER.removeCallbacks(SWIPE_TICK);
            MAIN_HANDLER.postDelayed(SWIPE_TICK, 250L);
        }
    }

    private static void toggle(View likeButton) {
        sActiveButton = new WeakReference<>(likeButton);
        boolean next = !sRunning;
        setRunning(next);
        Toast.makeText(
            likeButton.getContext(),
            next ? "Auto-Swipe TURBO ON (~" + sBaseIntervalMs + "ms)" : "Auto-Swipe OFF",
            Toast.LENGTH_SHORT
        ).show();
    }
}
