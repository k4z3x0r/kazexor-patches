/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class RecentSearchFilterTest {
    private final List<String> rows = Arrays.asList("a", "b", "c", null, "a");

    @Test public void disabledDoesNotInspectRows() {
        assertFalse(RecentSearchFilter.active(false, false, Collections.emptySet()));
        assertTrue(RecentSearchFilter.active(false, false, Collections.singleton("b")));
        assertTrue(RecentSearchFilter.active(true, false, Collections.emptySet()));
        assertTrue(RecentSearchFilter.active(false, true, Collections.emptySet()));
    }

    @Test public void blockedWinsOverAllowedWithoutChangingStorage() {
        assertEquals(Arrays.asList("a", "a"), RecentSearchFilter.select(rows, false, true,
            (row, uid) -> OfficialAccounts.shouldSuppressOaDecision(true, false, false, uid, null,
                new java.util.HashSet<>(Arrays.asList("a", "b")), Collections.singleton("b"), null), null, x -> (String) x));
        assertEquals(Arrays.asList("a", "b", "c", null, "a"), rows);
    }

    @Test public void shieldExcludesUnreadableAndLockedEvenWhenAllowed() {
        assertEquals(Collections.singletonList("c"), RecentSearchFilter.select(rows, true, true,
            (row, uid) -> "b".equals(uid), "a"::equals, x -> (String) x));
    }

    @Test public void individualBlocksPreserveUnrelatedUnknownRows() {
        assertEquals(Arrays.asList("a", "c", null, "a"), RecentSearchFilter.select(rows, false, false,
            (row, uid) -> "b".equals(uid), null, x -> (String) x));
    }
}
