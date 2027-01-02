/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.messenger;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class MessengerWave18ParityTest {

    @Before
    public void setUp() {
        MessengerSettings.clearTestState();
        MessengerWave18ParityHelpers.clearTestState();
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            MessengerSettings.markApplied(f.id);
            MessengerSettings.setFeatureEnabled(f, true);
        }
    }

    @Test
    public void chatFoldersAndTagsWorkIndependently() {
        MessengerWave18ParityHelpers.assignChatFolder("thread_1", "Work");
        MessengerWave18ParityHelpers.assignChatFolder("thread_2", "Family");
        MessengerWave18ParityHelpers.assignChatTag("thread_1", "VIP");

        assertEquals("Work", MessengerWave18ParityHelpers.getChatFolder("thread_1"));
        assertEquals(Arrays.asList("thread_1"), MessengerWave18ParityHelpers.listThreadsInFolder("Work"));
        assertEquals("VIP", MessengerWave18ParityHelpers.getChatTag("thread_1"));
    }

    @Test
    public void bubbleCornerStylesAndRecentThemesOrderCorrectly() {
        MessengerWave18ParityHelpers.setBubbleCornerStyle(MessengerWave18ParityHelpers.BUBBLE_SQUARE);
        assertEquals(5f, MessengerWave18ParityHelpers.resolveBubbleRadiusDp(false), 0.01f);

        MessengerWave18ParityHelpers.setBubbleCornerStyle(MessengerWave18ParityHelpers.BUBBLE_ROUND);
        assertEquals(26f, MessengerWave18ParityHelpers.resolveBubbleRadiusDp(false), 0.01f);

        MessengerWave18ParityHelpers.recordRecentTheme("aurora_glass");
        MessengerWave18ParityHelpers.recordRecentTheme("midnight_oled");
        List<String> sorted = MessengerWave18ParityHelpers.sortThemesRecentFirst(
                Arrays.asList("classic", "aurora_glass", "ocean", "midnight_oled"));
        assertEquals(Arrays.asList("midnight_oled", "aurora_glass", "classic", "ocean"), sorted);
    }

    @Test
    public void emoticonsPreservedAsTextAndForwardBatchCapsCleanly() {
        String preserved = MessengerWave18ParityHelpers.preserveTypedEmoticons("Hello :) how are you <3");
        assertTrue(preserved.contains(":\u2060)"));
        assertTrue(preserved.contains("<\u20603"));
        assertNotEquals("Hello :) how are you <3", preserved);

        assertTrue(MessengerWave18ParityHelpers.toggleForwardBatchSelection("mid.1"));
        assertTrue(MessengerWave18ParityHelpers.toggleForwardBatchSelection("mid.2"));
        assertEquals(2, MessengerWave18ParityHelpers.getForwardBatchCount());
        assertEquals(Arrays.asList("mid.1", "mid.2"), MessengerWave18ParityHelpers.consumeForwardBatch());
        assertEquals(0, MessengerWave18ParityHelpers.getForwardBatchCount());
    }

    @Test
    public void voiceQueueEffectsFacebookUrlsAndNotifGuardsWork() {
        MessengerWave18ParityHelpers.enqueueVoiceUri("file:///v1.m4a");
        MessengerWave18ParityHelpers.enqueueVoiceUri("file:///v2.m4a");
        assertEquals("file:///v2.m4a", MessengerWave18ParityHelpers.resolveNextVoiceUri("file:///v1.m4a"));

        MessengerWave18ParityHelpers.setDefaultSendEffect(MessengerWave18ParityHelpers.EFFECT_FIRE);
        assertEquals("fire", MessengerWave18ParityHelpers.resolveOutgoingMessageEffect(""));
        assertEquals("love", MessengerWave18ParityHelpers.resolveOutgoingMessageEffect("love"));

        assertTrue(MessengerWave18ParityHelpers.isFacebookWebUrl("https://www.facebook.com/k4z3x0r"));
        assertTrue(MessengerWave18ParityHelpers.isFacebookWebUrl("https://fb.watch/xyz"));
        assertFalse(MessengerWave18ParityHelpers.isFacebookWebUrl("https://github.com/k4z3x0r"));

        assertTrue(MessengerWave18ParityHelpers.shouldSuppressChatHeadsNotice("Chat heads active", "Tap to manage"));
        assertFalse(MessengerWave18ParityHelpers.shouldSuppressChatHeadsNotice("Alice", "Hello!"));

        MessengerWave18ParityHelpers.setCallBoostGainMb(1200);
        assertEquals(1200, MessengerWave18ParityHelpers.getCallBoostGainMb());
        assertTrue(MessengerWave18ParityHelpers.shouldConfirmMediaOrStickerSend("photo"));
        assertTrue(MessengerWave18ParityHelpers.shouldConfirmMediaOrStickerSend("sticker"));
        assertFalse(MessengerWave18ParityHelpers.shouldConfirmMediaOrStickerSend("text"));
    }
}
