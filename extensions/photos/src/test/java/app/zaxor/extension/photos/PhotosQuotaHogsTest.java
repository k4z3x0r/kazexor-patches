package app.zaxor.extension.photos;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosQuotaHogsTest {

    @Test
    public void noQuotaColumnMeansNoQuery() {
        assertNull(PhotosQuotaHogs.listSql(new HashSet<>(Arrays.asList("dedup_key", "state"))));
    }

    @Test
    public void queryUsesOnlyColumnsThatExist() {
        Set<String> bare = new HashSet<>(Arrays.asList("dedup_key", "quota_charged_bytes", "capture_timestamp"));
        String sql = PhotosQuotaHogs.listSql(bare);
        assertTrue(sql.contains("quota_charged_bytes > 0"));
        assertFalse(sql.contains("filename"));
        assertFalse(sql.contains("trash_timestamp"));
        Set<String> full = new HashSet<>(bare);
        full.addAll(Arrays.asList("filename", "state", "trash_timestamp"));
        assertTrue(PhotosQuotaHogs.listSql(full).contains("MAX(filename)"));
    }

    @Test
    public void reportTotalsEverythingAndNamesOnlyTheLargest() {
        List<PhotosQuotaHogs.Item> items = Arrays.asList(
                new PhotosQuotaHogs.Item("big.mp4", 3L * 1024 * 1024 * 1024, true),
                new PhotosQuotaHogs.Item("mid.jpg", 1024 * 1024, false),
                new PhotosQuotaHogs.Item("small.jpg", 1024, false));
        String text = PhotosQuotaHogs.formatReport(items, false, 2);
        assertTrue(text.contains("3 items count against your storage"));
        assertTrue(text.contains("Videos: 1"));
        assertTrue(text.contains("Photos: 2"));
        assertTrue(text.contains("big.mp4"));
        assertTrue(text.contains("mid.jpg"));
        assertFalse(text.contains("small.jpg"));
        assertTrue(text.contains("+1 more"));
    }

    @Test
    public void emptyListSaysNothingCounts() {
        assertTrue(PhotosQuotaHogs.formatReport(Collections.emptyList(), false, 2)
                .startsWith("No synced item counts against your storage."));
    }
}
