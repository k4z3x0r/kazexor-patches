package app.zaxor.extension.zalo.chat;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class MediaReviewTest {
    @Test public void detectsLocalNamesOnly() {
        for (String name : Arrays.asList("CCCD_123.jpg", "Căn cước.png", "Sao_kê.jpg", "Hộ chiếu.jpeg",
                "ScreenShot-2026.png", "Ảnh chụp màn hình.jpg", "Bank Statement 1.jpg", "CMND.jpg")) {
            assertTrue(name, ConfirmSendGuard.needsReview(name));
        }
        assertFalse(ConfirmSendGuard.needsReview("/passport/trip.jpg?token=cccd"));
        assertFalse(ConfirmSendGuard.needsReview("passportable.jpg"));
        assertFalse(ConfirmSendGuard.needsReview(null));
        assertEquals("pic.jpg", ConfirmSendGuard.extractSafeDisplayName("content://media/pic.jpg?token=/secret#ABC"));
    }

    @Test public void warnsForLaterItemWithoutEchoingNames() {
        String result = ConfirmSendGuard.reviewMedia(Arrays.asList("trip.jpg", "CCCD_123.jpg"), "trip.jpg", true);
        assertTrue(result.contains("Kiểm tra ảnh trước khi gửi"));
        assertFalse(result.contains("123"));
        assertTrue(ConfirmSendGuard.reviewMedia(Collections.nCopies(101, "a"), "a", false).contains("100"));
        assertEquals("Photo / Video: trip.jpg", ConfirmSendGuard.reviewMedia(Collections.singletonList("trip.jpg"), "trip.jpg", false));
    }

    @Test public void rejectsUnresolvedAndChangedRecipients() {
        assertTrue(ConfirmSendGuard.sameRecipient("a", "a", "b", "b"));
        assertFalse(ConfirmSendGuard.sameRecipient("a", "c", "b", "b"));
        assertFalse(ConfirmSendGuard.sameRecipient("a", "a", "b", "c"));
        assertFalse(ConfirmSendGuard.sameRecipient(null, null, "b", "b"));
        assertFalse(ConfirmSendGuard.sameRecipient("a", "a", "", ""));
    }
}
