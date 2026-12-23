/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.ApplicationExitInfo;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class SessionHealthTest {
    @Test public void pausedActivityCannotAuthorizeAnAsyncResult() {
        ZaloEnv.ensureActivityTracking(new android.app.Application());
        ZaloEnv.ensureActivityTracking(RuntimeEnvironment.getApplication());
        var first = Robolectric.buildActivity(Activity.class).setup();
        Activity owner = first.get();
        assertSame(owner, ZaloEnv.resumedActivity(owner));
        first.pause();
        assertNull(ZaloEnv.resumedActivity(owner));
        var second = Robolectric.buildActivity(Activity.class).setup();
        assertSame(second.get(), ZaloEnv.resumedActivity(owner));
        second.pause().stop().destroy();
        assertNull(ZaloEnv.resumedActivity(owner));
        first.resume();
        assertSame(owner, ZaloEnv.resumedActivity(owner));
        first.pause().stop().destroy();
    }
    @Test public void exitCountsDoNotClassifyUnknownReasonsAsCrashes() {
        SessionHealth.Counts counts = new SessionHealth.Counts();
        counts.add(ApplicationExitInfo.REASON_ANR);
        counts.add(ApplicationExitInfo.REASON_CRASH);
        counts.add(ApplicationExitInfo.REASON_CRASH_NATIVE);
        counts.add(ApplicationExitInfo.REASON_LOW_MEMORY);
        counts.add(ApplicationExitInfo.REASON_USER_REQUESTED);
        counts.add(-5);
        assertEquals(6, counts.total);
        assertEquals(1, counts.anr);
        assertEquals(2, counts.crash);
        assertEquals(1, counts.lowMemory);
        assertEquals(-1, SessionHealth.interval(-1, 10));
        assertEquals(-1, SessionHealth.interval(11, 10));
        assertEquals(80, SessionHealth.interval(20, 100));
        assertFalse(SessionHealth.installed());
    }
}
