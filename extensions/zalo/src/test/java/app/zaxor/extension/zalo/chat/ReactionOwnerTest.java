/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.widget.LinearLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ReactionOwnerTest {
    public static final class Picker extends LinearLayout {
        Object listener = new Object();
        public Picker(Activity a) { super(a); }
        public Object getListener() { return listener; }
    }
    @Test public void visibleListenerIdentityWinsOverCreationOrder() {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout root = new LinearLayout(a);
        a.setContentView(root);
        Picker first = new Picker(a), second = new Picker(a);
        root.addView(first);
        root.addView(second);
        ReactionControls.remember(first);
        ReactionControls.remember(second);
        assertSame(first, ReactionControls.pickerFor(first.listener));
        assertSame(second, ReactionControls.pickerFor(second.listener));
        assertFalse(ReactionControls.owns(first, first.listener, new Object()));
        Object old = second.listener;
        second.listener = first.listener;
        assertNull(ReactionControls.pickerFor(old));
        assertNull(ReactionControls.pickerFor(first.listener));
        root.removeView(second);
        assertSame(first, ReactionControls.pickerFor(first.listener));
        first.setVisibility(android.view.View.GONE);
        assertNull(ReactionControls.pickerFor(first.listener));
    }
    @Test public void nonActivityPickerUsesItsOwnWindowWithoutOverlayPermission() {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout root = new LinearLayout(a);
        a.setContentView(root);
        LinearLayout picker = new LinearLayout(a.getApplicationContext());
        root.addView(picker);
        org.robolectric.shadows.ShadowSettings.setCanDrawOverlays(false);
        EmojiReactionDialog.showAnchored(picker, false, false, emoji -> fail("unexpected reaction"));
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertTrue(dialog.isShowing());
        android.view.WindowManager.LayoutParams attrs = dialog.getWindow().getAttributes();
        assertEquals(android.view.WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG, attrs.type);
        assertSame(picker.getApplicationWindowToken(), attrs.token);
        dialog.dismiss();
    }
    @Test public void removingOwnerDismissesWithoutReaction() {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout root = new LinearLayout(a);
        a.setContentView(root);
        Picker picker = new Picker(a);
        root.addView(picker);
        EmojiReactionDialog.showAnchored(picker, true, true, emoji -> fail("unexpected reaction"));
        Dialog dialog = ShadowDialog.getLatestDialog();
        assertTrue(dialog.isShowing());
        root.removeView(picker);
        assertFalse(dialog.isShowing());
    }
}
