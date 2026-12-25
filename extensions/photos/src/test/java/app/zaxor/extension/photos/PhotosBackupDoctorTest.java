package app.zaxor.extension.photos;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static app.zaxor.extension.photos.PhotosBackupDoctor.Reason.*;
import static org.junit.Assert.*;

public class PhotosBackupDoctorTest {

    // Persisted upload states: 0 unknown, 1 finished, 2 pending, 3 failed, 4 preview finished.

    @Test
    public void classifiesEachReason() {
        assertEquals(FOLDER_OFF, PhotosBackupDoctor.classify(null, 0, 0, false));
        assertEquals(NOT_QUEUED, PhotosBackupDoctor.classify(null, 0, 0, true));
        assertEquals(WAITING, PhotosBackupDoctor.classify(2, 0, 0, true));
        assertEquals(WAITING, PhotosBackupDoctor.classify(4, 0, 0, true));
        assertEquals(RETRYING, PhotosBackupDoctor.classify(2, 0, 3, true));
        assertEquals(FAILED, PhotosBackupDoctor.classify(3, 0, 0, true));
        assertEquals(FAILED, PhotosBackupDoctor.classify(2, 6, 1, true));
    }

    @Test
    public void finishedUploadIsNotReportedEvenWithoutCloudCopyYet() {
        assertNull(PhotosBackupDoctor.classify(1, 0, 0, true));
        assertNull(PhotosBackupDoctor.classify(1, 0, 0, false));
    }

    @Test
    public void failureCodesHaveText() {
        assertEquals("File too large", PhotosBackupDoctor.failureText(6, false));
        assertEquals("Upload failed (code 99)", PhotosBackupDoctor.failureText(99, false));
    }

    @Test
    public void listQueryUsesOnlyColumnsThatExist() {
        Set<String> bare = new HashSet<>(Arrays.asList("dedup_key", "content_uri"));
        String sql = PhotosBackupDoctor.listSql(bare);
        assertFalse(sql.contains("trash_timestamp"));
        assertFalse(sql.contains("l.bucket_id"));
        assertTrue(sql.contains("NOT EXISTS (SELECT 1 FROM remote_media"));
        Set<String> full = new HashSet<>(bare);
        full.addAll(Arrays.asList("state", "trash_timestamp", "bucket_id", "in_camera_folder", "folder_name"));
        assertTrue(PhotosBackupDoctor.listSql(full).contains("l.in_camera_folder"));
    }

    @Test
    public void listIsNotCappedSoTheTotalIsReal() {
        assertFalse(PhotosBackupDoctor.listSql(new HashSet<>()).contains("LIMIT"));
    }

    @Test
    public void saysToCheckBackupOnlyWhenNothingIsQueued() {
        PhotosBackupDoctor.Item idle = new PhotosBackupDoctor.Item("k1", "a.jpg", NOT_QUEUED, 0);
        PhotosBackupDoctor.Item queued = new PhotosBackupDoctor.Item("k2", "b.jpg", WAITING, 0);
        assertTrue(PhotosBackupDoctor.formatReport(Collections.singletonList(idle), false, 5)
                .contains("check that Backup is on"));
        assertFalse(PhotosBackupDoctor.formatReport(Arrays.asList(idle, queued), false, 5)
                .contains("check that Backup is on"));
    }

    @Test
    public void retryOnlyTouchesFailedRows() {
        assertTrue(PhotosBackupDoctor.RETRY_SQL.contains("(state = 3 OR permanent_failure_reason > 0)"));
        assertTrue(PhotosBackupDoctor.RETRY_SQL.contains("dedup_key = ?"));
    }

    @Test
    public void reportGroupsByReasonAndCapsNames() {
        List<PhotosBackupDoctor.Item> items = Arrays.asList(
                new PhotosBackupDoctor.Item("k1", "DCIM/a.jpg", FAILED, 6),
                new PhotosBackupDoctor.Item("k2", "b.jpg", WAITING, 0),
                new PhotosBackupDoctor.Item("k3", "c.jpg", WAITING, 0));
        String text = PhotosBackupDoctor.formatReport(items, false, 1);
        assertTrue(text.contains("3 not backed up"));
        assertTrue(text.contains("DCIM/a.jpg — File too large"));
        assertTrue(text.contains("Waiting to upload (2)"));
        assertTrue(text.contains("+1 more"));
        assertFalse(text.contains("c.jpg"));
        assertEquals("Everything on this phone is backed up.",
                PhotosBackupDoctor.formatReport(Collections.emptyList(), false, 1));
    }
}
