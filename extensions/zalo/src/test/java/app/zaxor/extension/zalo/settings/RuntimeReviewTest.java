/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import app.zaxor.extension.zalo.chat.ZaloScheduledMessages;
import app.zaxor.extension.zalo.chat.ZaloScheduledMessages.Entry;
import app.zaxor.extension.zalo.media.ZaloMediaAutoPurge;
import java.io.File;
import java.nio.file.Files;
import java.util.Calendar;
import java.util.Collections;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class RuntimeReviewTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    @Test public void registrationAndObservationNeverImplySuccess() {
        assertEquals(PatchDiagnostics.State.ABSENT, PatchDiagnostics.state(false, true, false, true));
        assertEquals(PatchDiagnostics.State.UNAVAILABLE, PatchDiagnostics.state(true, false, false, true));
        assertEquals(PatchDiagnostics.State.DISABLED, PatchDiagnostics.state(true, true, true, true));
        assertEquals(PatchDiagnostics.State.APPLIED, PatchDiagnostics.state(true, true, false, false));
        assertEquals(PatchDiagnostics.State.OBSERVED, PatchDiagnostics.state(true, true, false, true));
    }

    @Test public void onlyExactCommandIsClaimed() {
        assertTrue(ScheduledDrafts.command("/hen"));
        assertTrue(ScheduledDrafts.command("/hen hello"));
        assertFalse(ScheduledDrafts.command("/henry"));
        assertFalse(ScheduledDrafts.command("hello /hen"));
        assertFalse(ScheduledDrafts.command(null));
    }

    @Test public void missedBirthdaysAdvanceToFutureWithoutReplay() {
        Calendar when = Calendar.getInstance();
        when.clear();
        when.set(2020, Calendar.JUNE, 8, 10, 0);
        Entry birthday = new Entry("x", "", "", "x\t\u0001", when.getTimeInMillis(), "YEARLY", "PENDING");
        when.set(Calendar.YEAR, 2026);
        long next = ZaloScheduledMessages.nextTrigger(birthday, when.getTimeInMillis());
        when.add(Calendar.YEAR, 1);
        assertEquals(when.getTimeInMillis(), next);
        assertTrue(ZaloScheduledMessages.serializeQueue(Collections.singletonList(birthday)).contains("x\\u0009\\u0001"));
        assertEquals(0L, ZaloScheduledMessages.nextTrigger(new Entry("x", "", "", "x", 100, "ONCE", "PENDING"), 101));
    }

    @Test public void reviewedCacheExcludesChangedNewAndProtectedFiles() throws Exception {
        File root = tmp.newFolder("cache");
        long now = System.currentTimeMillis();
        long old = now - 40L * 86400000L;
        File stale = new File(root, "a");
        File changed = new File(root, "b");
        File vault = new File(root, "secret.KXV");
        for (File file : new File[]{stale, changed, vault}) {
            Files.write(file.toPath(), new byte[8]);
            assertTrue(file.setLastModified(old));
        }
        ZaloMediaAutoPurge.Preview plan = ZaloMediaAutoPurge.preview(root, 30, now);
        assertEquals(16, plan.report().bytesReclaimed);
        Files.write(changed.toPath(), new byte[9]);
        File later = new File(root, "later");
        assertTrue(later.createNewFile());
        assertTrue(later.setLastModified(old));
        assertEquals(1, plan.deleteApproved().filesDeleted);
        assertFalse(stale.exists());
        assertTrue(changed.exists() && vault.exists() && later.exists());
        assertEquals(0, plan.deleteApproved().filesDeleted);
    }
}
