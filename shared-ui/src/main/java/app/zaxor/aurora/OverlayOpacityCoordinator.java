package app.zaxor.aurora;

import android.content.Context;
import android.os.Build;
import android.view.View;
import android.view.WindowManager;

import java.util.Map;
import java.util.WeakHashMap;

/** Keeps the combined opacity of the host's passthrough overlay windows within Android's limit. */
public final class OverlayOpacityCoordinator {
    private static final WeakHashMap<View, State> WINDOWS = new WeakHashMap<>();

    private static final class State {
        WindowManager.LayoutParams params;
        final float requestedAlpha;
        final float maximum;
        float appliedAlpha;

        State(WindowManager.LayoutParams lp, float requested, float maximum) {
            params = lp;
            requestedAlpha = requested;
            appliedAlpha = lp.alpha;
            this.maximum = maximum;
        }
    }

    interface Updater {
        boolean update(View view, WindowManager.LayoutParams params, float alpha);
    }

    private static final Updater FRAMEWORK_UPDATER = (view, params, alpha) -> {
        if (!view.isAttachedToWindow() || view.getContext() == null) return false;
        Context context = view.getContext();
        WindowManager manager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (manager == null) return false;
        // Commit a copy first: if WindowManager rejects it, preserve the actual previous opacity.
        WindowManager.LayoutParams copy = new WindowManager.LayoutParams();
        copy.copyFrom(params);
        copy.alpha = alpha;
        manager.updateViewLayout(view, copy);
        params.alpha = alpha;
        return true;
    };

    private OverlayOpacityCoordinator() { }

    public static void sanitize(View view, WindowManager.LayoutParams params,
            boolean passthrough, float maximum) {
        sanitize(view, params, passthrough, maximum, Build.VERSION.SDK_INT, FRAMEWORK_UPDATER);
    }

    static synchronized void sanitize(View view, WindowManager.LayoutParams params,
            boolean passthrough, float maximum, int sdk, Updater updater) {
        if (view == null || params == null) return;
        if (!passthrough || sdk < 31) {
            WINDOWS.remove(view);
            return;
        }
        float limit = finiteAlpha(maximum);
        State previous = WINDOWS.get(view);
        float requested = finiteAlpha(params.alpha);
        if (previous != null && previous.params == params
                && Float.compare(params.alpha, previous.appliedAlpha) == 0) {
            requested = previous.requestedAlpha;
        }
        State current = new State(params, requested, limit);
        WINDOWS.put(view, current);
        for (State state : WINDOWS.values()) limit = Math.min(limit, state.maximum);
        // All previously registered windows must be adjusted, not just the newest one.
        float equalShare = (float) (1.0 - Math.pow(1.0 - limit, 1.0 / WINDOWS.size()));
        equalShare = Math.max(0f, Math.nextDown(equalShare));
        for (Map.Entry<View, State> entry : WINDOWS.entrySet()) {
            if (entry.getKey() == view) continue;
            State state = entry.getValue();
            WindowManager.LayoutParams sibling = state.params;
            if (sibling == null) continue;
            float target = Math.min(state.requestedAlpha, equalShare);
            if (Float.compare(target, state.appliedAlpha) == 0) continue;
            try {
                if (updater.update(entry.getKey(), sibling, target)) {
                    state.appliedAlpha = target;
                    // WindowManager may install a copy on ViewRoot. Track that accepted object;
                    // holding LayoutParams does not retain the weak View key.
                    android.view.ViewGroup.LayoutParams installed = entry.getKey().getLayoutParams();
                    state.params = installed instanceof WindowManager.LayoutParams
                            ? (WindowManager.LayoutParams) installed : sibling;
                }
            } catch (RuntimeException ignored) {
                // A detached/rejected sibling keeps its last known alpha; residual budgeting below
                // still protects outside input without changing Android's security configuration.
            }
        }
        double transmission = 1.0;
        for (Map.Entry<View, State> entry : WINDOWS.entrySet()) {
            if (entry.getKey() != view) transmission *= 1.0 - entry.getValue().appliedAlpha;
        }
        double remaining = transmission <= 0.0 ? 0.0 : 1.0 - (1.0 - limit) / transmission;
        float residual = Math.max(0f, Math.nextDown((float) Math.max(0.0, remaining)));
        params.alpha = Math.min(requested, Math.min(equalShare, residual));
        // This sanitizer runs before the host's update call. Until another successful sibling
        // update confirms a decrease, retain the larger previous opacity in our accounting.
        // A failed host update must never create imaginary free opacity for a later window.
        current.appliedAlpha = previous == null ? params.alpha
                : Math.max(previous.appliedAlpha, params.alpha);
    }

    /** Removal never increases remaining windows' opacity or changes their input flags. */
    public static synchronized void remove(View view) {
        WINDOWS.remove(view);
    }

    private static float finiteAlpha(float value) {
        return Float.isNaN(value) ? 0f : Math.max(0f, Math.min(1f, value));
    }
}
