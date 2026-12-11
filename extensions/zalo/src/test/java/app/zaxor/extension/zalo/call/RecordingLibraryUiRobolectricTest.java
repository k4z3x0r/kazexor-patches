/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.os.Environment;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;

/**
 * End-to-end Robolectric verification for per-contact Call Recording History:
 * ledger persistence, legacy disk merging, strict contact isolation, and live UI filtering
 * across Incoming / Outgoing directions and Time-of-Day slots.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class RecordingLibraryUiRobolectricTest {

    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    private File writeDummyRecording(String name) throws Exception {
        File dir = new File(activity.getExternalFilesDir(Environment.DIRECTORY_MUSIC), RecordingSaver.FOLDER);
        if (!dir.isDirectory()) {
            assertTrue(dir.mkdirs());
        }
        File file = new File(dir, name);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(new byte[64]);
        }
        return file;
    }

    @Test
    public void indexLedgerAndEnrichedScanIsolatePerContactRecordingsAndSupportLegacyFiles() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 11, 9, 15, 0);
        long morningTs = cal.getTimeInMillis();
        cal.set(2026, Calendar.DECEMBER, 11, 22, 25, 0);
        long nightTs = cal.getTimeInMillis();

        File fIn = writeDummyRecording("Lan_Anh_in_20261211_091500.m4a");
        File fOut = writeDummyRecording("Lan_Anh_out_20261211_222500.m4a");
        // Legacy pre-index file on disk for same contact (not recorded in CallRecordingIndex)
        File fLegacy = writeDummyRecording("Lan_Anh_in_20261210_151000.m4a");
        // Recording belonging to a different contact must NEVER bleed into Lan Anh
        File fOther = writeDummyRecording("Minh_Tuan_out_20261211_140000.m4a");

        CallRecordingIndex.recordSaved(activity, "888001", "Lan Anh", fIn.getName(), null, fIn,
            false, false, false, morningTs, 65_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "888001", "Lan Anh", fOut.getName(), null, fOut,
            true, false, false, nightTs, 120_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "999002", "Minh Tuấn", fOther.getName(), null, fOther,
            true, false, false, morningTs, 45_000L, 64L);

        assertEquals(2, CallRecordingIndex.countForConversationCached(activity, "888001", "Lan Anh"));
        assertEquals(1, CallRecordingIndex.countForConversationCached(activity, "999002", "Minh Tuấn"));

        List<RecordingLibrary.Item> forLanAnh =
            RecordingLibrary.scanEnrichedRecordings(activity, "888001", "Lan Anh");
        assertEquals("Should merge 2 indexed + 1 legacy disk file for Lan Anh", 3, forLanAnh.size());
        for (RecordingLibrary.Item it : forLanAnh) {
            assertFalse("Other contact recording must not leak", it.displayName.contains("Minh_Tuan"));
        }

        // Removing an entry updates cached count immediately
        CallRecordingIndex.removeMatching(activity, null, fOut, fOut.getName());
        assertEquals(1, CallRecordingIndex.countForConversationCached(activity, "888001", "Lan Anh"));
    }

    @Test
    public void perContactDialogRendersDirectionAndTimeSlotChipsAndFiltersLive() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 11, 8, 20, 0);
        long morningTs = cal.getTimeInMillis();
        cal.set(2026, Calendar.DECEMBER, 11, 22, 40, 0);
        long nightTs = cal.getTimeInMillis();

        File fMorningIn = writeDummyRecording("Thu_Ha_in_20261211_082000.m4a");
        File fNightOut = writeDummyRecording("Thu_Ha_out_20261211_224000.m4a");
        CallRecordingIndex.recordSaved(activity, "555001", "Thu Hà", fMorningIn.getName(), null, fMorningIn,
            false, false, false, morningTs, 80_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "555001", "Thu Hà", fNightOut.getName(), null, fNightOut,
            true, false, false, nightTs, 95_000L, 64L);

        RecordingLibrary.showForConversation(activity, "555001", "Thu Hà");
        // Wait briefly for IO executor scan then drain main looper
        Thread.sleep(250);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull("Per-contact Call Recordings dialog should be shown", dialog);
        assertTrue(dialog.isShowing());

        View root = dialog.findViewById(android.R.id.content);
        List<TextView> allTextViews = new ArrayList<>();
        collectTextViews(root, allTextViews);

        boolean foundTitle = false;
        TextView incomingChip = null;
        TextView nightChip = null;
        for (TextView tv : allTextViews) {
            String s = tv.getText() == null ? "" : tv.getText().toString();
            if (s.contains("Thu Hà")) foundTitle = true;
            if (s.contains("↙") && s.contains("(1)")) incomingChip = tv;
            if (s.contains("22–05")) nightChip = tv;
        }
        assertTrue("Dialog header should show contact display name", foundTitle);
        assertNotNull("Incoming direction chip with count (1) must be present", incomingChip);
        assertNotNull("Night time-slot chip (22–05) must be present", nightChip);

        // Tap Incoming filter -> should keep morning incoming and exclude night outgoing
        incomingChip.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue("Morning incoming recording must stay visible under Incoming filter",
            containsText(root, fMorningIn.getName()));
        assertFalse("Night outgoing recording must be hidden under Incoming filter",
            containsText(root, fNightOut.getName()));

        // Also tap Night time-slot while Incoming is selected -> 0 matches cleanly rendered
        nightChip.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertFalse(containsText(root, fMorningIn.getName()));

        dialog.dismiss();
    }

    @Test
    public void recordingNotesAndTagsPersistAndFilterLiveInUi() throws Exception {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 11, 10, 30, 0);
        long ts = cal.getTimeInMillis();

        File fTagged = writeDummyRecording("Khach_VIP_in_20261211_103000.m4a");
        File fPlain = writeDummyRecording("Khach_VIP_out_20261211_110000.m4a");
        CallRecordingIndex.recordSaved(activity, "666001", "Khách VIP", fTagged.getName(), null, fTagged,
            false, false, false, ts, 90_000L, 64L);
        CallRecordingIndex.recordSaved(activity, "666001", "Khách VIP", fPlain.getName(), null, fPlain,
            true, false, false, ts + 1800_000L, 60_000L, 64L);

        CallRecordingIndex.updateMetadata(activity, null, fTagged, fTagged.getName(), "666001", "Khách VIP",
            false, false, false, ts, 90_000L, 64L,
            CallRecordingIndex.TAG_IMPORTANT, "Báo giá gói Enterprise 2027");
        Thread.sleep(200);
        CallRecordingIndex.invalidateCache();

        List<RecordingLibrary.Item> items = RecordingLibrary.scanEnrichedRecordings(activity, "666001", "Khách VIP");
        assertEquals(2, items.size());
        boolean foundMemo = false;
        for (RecordingLibrary.Item it : items) {
            if (it.displayName.equals(fTagged.getName())) {
                assertEquals(CallRecordingIndex.TAG_IMPORTANT, it.tag);
                assertEquals("Báo giá gói Enterprise 2027", it.note);
                foundMemo = true;
            }
        }
        assertTrue("Updated note & tag must survive cache invalidation and reload from disk", foundMemo);

        RecordingLibrary.showForConversation(activity, "666001", "Khách VIP");
        Thread.sleep(250);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Dialog dialog = ShadowDialog.getLatestDialog();
        assertNotNull(dialog);
        View root = dialog.findViewById(android.R.id.content);
        assertTrue("Card should render persisted memo note", containsText(root, "Báo giá gói Enterprise 2027"));

        // Tap '★ Important' / '★ Quan trọng' tag filter chip -> hides untagged recording
        List<TextView> allTvs = new ArrayList<>();
        collectTextViews(root, allTvs);
        TextView importantChip = null;
        for (TextView tv : allTvs) {
            String s = tv.getText() == null ? "" : tv.getText().toString();
            if (s.startsWith("★")) {
                importantChip = tv;
                break;
            }
        }
        assertNotNull("Important tag filter chip must exist", importantChip);
        importantChip.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue(containsText(root, fTagged.getName()));
        assertFalse("Untagged call must be hidden when Important tag chip is active",
            containsText(root, fPlain.getName()));

        dialog.dismiss();
    }

    @Test
    public void conversationMenuRegistryExtractsDirectTitleCleanly() {
        Object row = new Object() {
            @SuppressWarnings("unused")
            final String displayName = "Hải Yến";
        };
        assertEquals("Hải Yến", ConversationMenuRegistry.extractConversationTitle(row, "12345"));
    }

    private static void collectTextViews(View v, List<TextView> out) {
        if (v == null) return;
        if (v instanceof TextView) out.add((TextView) v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextViews(vg.getChildAt(i), out);
            }
        }
    }

    private static boolean containsText(View root, String needle) {
        List<TextView> tvs = new ArrayList<>();
        collectTextViews(root, tvs);
        for (TextView tv : tvs) {
            if (tv.getText() != null && tv.getText().toString().contains(needle)) return true;
        }
        return false;
    }
}
