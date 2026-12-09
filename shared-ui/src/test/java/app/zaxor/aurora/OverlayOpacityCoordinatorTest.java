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
}
