/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.passcode;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class BiometricChatScopeTest {
    @Test public void graceIsScopedToAnIdentifiedAccountAndThread() {
        assertNotEquals(BiometricLock.chatUnlockKey("first", "group_1"),
            BiometricLock.chatUnlockKey("second", "group_1"));
        assertNotEquals(BiometricLock.chatUnlockKey("a", "bc"), BiometricLock.chatUnlockKey("ab", "c"));
        assertNull(BiometricLock.chatUnlockKey(null, "group_1"));
        assertNull(BiometricLock.chatUnlockKey("default", "group_1"));
        assertNull(BiometricLock.chatUnlockKey("first", ""));
    }

    @Test public void unknownAndForeignAccountChecksCannotFindAGraceEntry() {
        assertNull(BiometricLock.currentChatUnlockKey("first", null, "group_1"));
        assertNull(BiometricLock.currentChatUnlockKey("first", "second", "group_1"));
        assertNull(BiometricLock.currentChatUnlockKey("default", "first", "group_1"));
        assertEquals(BiometricLock.chatUnlockKey("first", "group_1"),
            BiometricLock.currentChatUnlockKey(null, "first", "group_1"));
    }
}
