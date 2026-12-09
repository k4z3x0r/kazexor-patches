package app.zaxor.aurora;

import android.view.View;
import android.view.WindowManager;

import org.junit.Test;

import static org.junit.Assert.*;

public class OverlayOpacityCoordinatorTest {
    private static WindowManager.LayoutParams params(float alpha) {
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.alpha = alpha;
        return lp;
    }

    private static void withinLimit(float maximum, WindowManager.LayoutParams... windows) {
        double transmission = 1.0;
        for (WindowManager.LayoutParams lp : windows) transmission *= 1.0 - lp.alpha;
        assertTrue("Combined opacity exceeded " + maximum + ": " + (1.0 - transmission),
                1.0 - transmission <= maximum + 0.000001);
    }

    @Test public void sequentialRegistrationRebalancesPreviouslyRegisteredWindows() {
        View a = new View(null), b = new View(null), c = new View(null);
        WindowManager.LayoutParams first = params(.8f), second = params(.8f), third = params(.8f);
        final int[] updates = {0};
        OverlayOpacityCoordinator.Updater updater = (view, lp, alpha) -> {
            updates[0]++;
            lp.alpha = alpha;
            return true;
        };
        try {
            OverlayOpacityCoordinator.sanitize(a, first, true, .8f, 35, updater);
            OverlayOpacityCoordinator.sanitize(b, second, true, .8f, 35, updater);
            assertTrue("First window must also be reduced", first.alpha < .8f);
            withinLimit(.8f, first, second);
            OverlayOpacityCoordinator.sanitize(c, third, true, .8f, 35, updater);
            withinLimit(.8f, first, second, third);
            assertTrue(updates[0] >= 3);
        } finally {
            OverlayOpacityCoordinator.remove(a);
            OverlayOpacityCoordinator.remove(b);
            OverlayOpacityCoordinator.remove(c);
        }
    }

    @Test public void rejectedSiblingUpdateUsesRemainingRealOpacityBudget() {
        View a = new View(null), b = new View(null);
        WindowManager.LayoutParams first = params(.8f), second = params(.8f);
        OverlayOpacityCoordinator.Updater reject = (view, lp, alpha) -> false;
        try {
            OverlayOpacityCoordinator.sanitize(a, first, true, .8f, 35, reject);
            OverlayOpacityCoordinator.sanitize(b, second, true, .8f, 35, reject);
            withinLimit(.8f, first, second);
            assertTrue(second.alpha < .00001f);
        } finally {
            OverlayOpacityCoordinator.remove(a);
            OverlayOpacityCoordinator.remove(b);
        }
    }

    @Test public void hostTransparencyIsPreservedAndRemovalReleasesBudget() {
        View a = new View(null), b = new View(null);
        WindowManager.LayoutParams first = params(.1f), second = params(.8f);
        OverlayOpacityCoordinator.Updater update = (view, lp, alpha) -> { lp.alpha = alpha; return true; };
        try {
            OverlayOpacityCoordinator.sanitize(a, first, true, .8f, 35, update);
            OverlayOpacityCoordinator.sanitize(b, second, true, .8f, 35, update);
            assertEquals(.1f, first.alpha, .000001f);
            withinLimit(.8f, first, second);
            OverlayOpacityCoordinator.remove(a);
            OverlayOpacityCoordinator.sanitize(b, second, true, .8f, 35, update);
            assertEquals(.8f, second.alpha, .000001f);
        } finally {
            OverlayOpacityCoordinator.remove(a);
            OverlayOpacityCoordinator.remove(b);
        }
    }

    @Test public void stricterSystemLimitAndZeroLimitRemainSafe() {
        View a = new View(null), b = new View(null);
        WindowManager.LayoutParams first = params(.8f), second = params(.8f);
        OverlayOpacityCoordinator.Updater update = (view, lp, alpha) -> { lp.alpha = alpha; return true; };
        try {
            OverlayOpacityCoordinator.sanitize(a, first, true, .8f, 35, update);
            OverlayOpacityCoordinator.sanitize(b, second, true, .2f, 35, update);
            withinLimit(.2f, first, second);
            OverlayOpacityCoordinator.sanitize(b, second, true, 0f, 35, update);
            withinLimit(0f, first, second);
        } finally {
            OverlayOpacityCoordinator.remove(a);
            OverlayOpacityCoordinator.remove(b);
        }
    }

    @Test public void touchableAndPreAndroid12WindowsKeepHostAlphaAndFlags() {
        View view = new View(null);
        WindowManager.LayoutParams lp = params(.65f);
        lp.flags = 1234;
        OverlayOpacityCoordinator.Updater unexpected = (v, p, alpha) -> { fail("No update expected"); return false; };
        OverlayOpacityCoordinator.sanitize(view, lp, false, .8f, 35, unexpected);
        assertEquals(.65f, lp.alpha, 0f);
        assertEquals(1234, lp.flags);
        OverlayOpacityCoordinator.sanitize(view, lp, true, .8f, 30, unexpected);
        assertEquals(.65f, lp.alpha, 0f);
    }

    @Test public void siblingLayoutParamsReplacementRemainsTrackedAcrossRegistrations() {
        class Window extends View {
            android.view.ViewGroup.LayoutParams installed;
            Window() { super(null); }
            @Override public android.view.ViewGroup.LayoutParams getLayoutParams() { return installed; }
        }
        Window a = new Window(), b = new Window(), c = new Window();
        WindowManager.LayoutParams first = params(.8f), second = params(.8f), third = params(.8f);
        a.installed = first;
        b.installed = second;
        c.installed = third;
        OverlayOpacityCoordinator.Updater replacing = (view, lp, alpha) -> {
            WindowManager.LayoutParams copy = new WindowManager.LayoutParams();
            copy.copyFrom(lp);
            copy.alpha = alpha;
            ((Window) view).installed = copy;
            return true;
        };
        try {
            OverlayOpacityCoordinator.sanitize(a, first, true, .8f, 35, replacing);
            OverlayOpacityCoordinator.sanitize(b, second, true, .8f, 35, replacing);
            assertNotSame(first, a.installed);
            // Discard the host reference to the original object; later registration must still
            // update the actual installed sibling rather than an obsolete LayoutParams object.
            first = null;
            OverlayOpacityCoordinator.sanitize(c, third, true, .8f, 35, replacing);
            withinLimit(.8f, (WindowManager.LayoutParams) a.installed,
                    (WindowManager.LayoutParams) b.installed, third);
            float previousAlpha = ((WindowManager.LayoutParams) a.installed).alpha;
            OverlayOpacityCoordinator.remove(c);
            OverlayOpacityCoordinator.sanitize(a, (WindowManager.LayoutParams) a.installed,
                    true, .8f, 35, replacing);
            assertTrue(((WindowManager.LayoutParams) a.installed).alpha > previousAlpha);
        } finally {
            OverlayOpacityCoordinator.remove(a);
            OverlayOpacityCoordinator.remove(b);
            OverlayOpacityCoordinator.remove(c);
        }
    }

    @Test public void touchableTransitionRestoresProvenRawHostOpacity() {
        OverlayOpacityCoordinator.Updater update = (view, lp, alpha) -> { lp.alpha = alpha; return true; };
        for (float original : new float[]{1f, .65f, .25f, 0f}) {
            View view = new View(null);
            WindowManager.LayoutParams lp = params(Math.min(original, .8f));
            try {
                // The runtime wrapper forwards alpha captured BEFORE its individual-window cap.
                OverlayOpacityCoordinator.sanitize(view, lp, true, .8f, 35, update, original, false);
                float rawAtTransition = lp.alpha;
                OverlayOpacityCoordinator.sanitize(view, lp, false, .8f, 35, update,
                        rawAtTransition, true);
                assertEquals(original, lp.alpha, 0f);
            } finally {
                OverlayOpacityCoordinator.remove(view);
            }
        }
    }

    @Test public void hostAlphaChangeWinsOverSavedPassthroughOpacity() {
        View view = new View(null);
        WindowManager.LayoutParams lp = params(.8f);
        OverlayOpacityCoordinator.Updater update = (v, p, alpha) -> { p.alpha = alpha; return true; };
        try {
            OverlayOpacityCoordinator.sanitize(view, lp, true, .8f, 35, update, 1f, false);
            lp.alpha = .4f; // Host fade animation, not a previously applied patch value.
            assertEquals(.4f, OverlayOpacityCoordinator.requestedAlpha(view, lp), 0f);
            OverlayOpacityCoordinator.sanitize(view, lp, false, .8f, 35, update, .4f, true);
            assertEquals(.4f, lp.alpha, 0f);
        } finally {
            OverlayOpacityCoordinator.remove(view);
        }
    }

    @Test public void hiddenAndEmptyProxyTransitionsNeverRestoreVisibleAlpha() {
        View view = new View(null);
        WindowManager.LayoutParams lp = params(.8f);
        OverlayOpacityCoordinator.Updater update = (v, p, alpha) -> { p.alpha = alpha; return true; };
        try {
            OverlayOpacityCoordinator.sanitize(view, lp, true, .8f, 35, update, 1f, false);
            float rawBeforeHide = lp.alpha;
            assertEquals(1f, OverlayOpacityCoordinator.requestedAlpha(view, lp), 0f);
            lp.alpha = 0f; // Host adapter deliberately hides this window or empty touch proxy.
            OverlayOpacityCoordinator.sanitize(view, lp, false, .8f, 35, update, rawBeforeHide, false);
            assertEquals(0f, lp.alpha, 0f);
        } finally {
            OverlayOpacityCoordinator.remove(view);
        }
    }
}
