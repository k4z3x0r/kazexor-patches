/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class MuteMentionAllTest {
    @Test
    public void perGroupOverrideRequiresAnIdentifiedAccountAndGroup() {
        assertNull(MuteMentionAll.overrideKey(null, "group_123"));
        assertNull(MuteMentionAll.overrideKey("", "group_123"));
        assertNull(MuteMentionAll.overrideKey("a", "group_"));
        assertNull(MuteMentionAll.overrideKey("a", "123"));
        assertNotEquals(MuteMentionAll.overrideKey("a", "group_123"),
            MuteMentionAll.overrideKey("b", "group_123"));
    }

    @Test
    public void explicitAllowAndBlockTakePrecedenceOverGlobalPreference() {
        assertTrue(MuteMentionAll.resolveOverride("block", false));
        assertFalse(MuteMentionAll.resolveOverride("allow", true));
        assertTrue(MuteMentionAll.resolveOverride(null, true));
        assertFalse(MuteMentionAll.resolveOverride(null, false));
    }
}
