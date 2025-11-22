package TakeAHike.Data;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReviewTest {

    @Test
    void constructorStoresValuesCorrectly() {
        Review review = new Review(1, "trail123", "Great trail!", "img1.jpg,img2.jpg", true, "Translation", 5, 42);

        assertEquals(1, review.getId());
        assertEquals("trail123", review.getTrailId());
        assertEquals("Great trail!", review.getText());
        assertEquals("Translation", review.getTranslation());
        assertEquals("img1.jpg,img2.jpg", review.getImageUrls());
        assertEquals(5, review.getRating());
        assertTrue(review.isCultural());
        assertEquals(42, review.getUserId());
    }

    @Test
    void getImageUrlsListSplitsCorrectly() {
        Review review = new Review(1, "trail1", "Nice", "img1.jpg,img2.jpg,img3.jpg", false, "Translation", 3, 5);
        List<String> images = review.getImageUrlsList();

        assertEquals(3, images.size());
        assertEquals("img1.jpg", images.get(0));
        assertEquals("img2.jpg", images.get(1));
        assertEquals("img3.jpg", images.get(2));
    }

    @Test
    void getImageUrlsListHandlesEmptyAndNull() {
        Review reviewEmpty = new Review(1, "trail1", "Nice", "", false, "Translation", 3, 5);
        Review reviewNull = new Review(2, "trail2", "Nice", null, false, "Translation", 3, 5);

        assertTrue(reviewEmpty.getImageUrlsList().isEmpty());
        assertTrue(reviewNull.getImageUrlsList().isEmpty());
    }

    @Test
    void equalsMethodWorksCorrectly() {
        Review review1 = new Review(1, "trail123", "Great trail!", "img.jpg", true, "Translation", 5, 42);
        Review review2 = new Review(1, "trail123", "Great trail!", "img2.jpg", true, "Translation2", 5, 43);
        Review review3 = new Review(2, "trail123", "Great trail!", "img.jpg", true, "Translation", 5, 42);

        assertEquals(review1, review2, "Reviews with same id, trailId, text, and rating should be equal");
        assertNotEquals(review1, review3, "Reviews with different id should not be equal");
    }

    @Test
    void setIdUpdatesIdCorrectly() {
        Review review = new Review(0, "trail1", "Text", "img.jpg", false, "Translation", 3, 1);
        review.setId(99);
        assertEquals(99, review.getId());
    }
}
