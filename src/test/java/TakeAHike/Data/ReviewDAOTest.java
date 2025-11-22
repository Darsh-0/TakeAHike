package TakeAHike.Data;

import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ReviewDAOTest {
    Database db;
    ReviewDAO reviewDAO;
    TrailDAO trailDAO;
    Trail trail;
    Review review1;
    Review review2;
    Review review3;

    String databaseURL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/testDatabase.db";

    @BeforeAll
    void setupDatabase() {
        db = new Database(databaseURL, false);
        reviewDAO = new ReviewDAO(db);
        trailDAO = new TrailDAO(db);
    }

    @BeforeEach
    void setupTestData() {
        // Clean and create a test trail
        trail = new Trail("123", "Test Trail", "Description", "Easy", 60, null, null, 1d, -43.53, 172.63, 1d, null,"1hr");
        trailDAO.deleteTrail("trails", trail.getId());
        trailDAO.addTrail(trail, "trails");

        // Add reviews
        review1 = new Review(0, "123", "Cultural review", "img1.jpg", true, "translation", 5, 1);
        reviewDAO.addReview(review1);

        review2 = new Review(0, "123", "Regular review", "img2.jpg", false, "translation", 3, 2);
        reviewDAO.addReview(review2);

        review3 = new Review(0, "123", "Low rating review", "img3.jpg", false, "translation", 1, 3);
        reviewDAO.addReview(review3);
    }

    @AfterEach
    void cleanupTestData() {
        reviewDAO.deleteReview(review1);
        reviewDAO.deleteReview(review2);
        reviewDAO.deleteReview(review3);
        trailDAO.deleteTrail("trails", trail.getId());
    }

    @Test
    void addAndGetReviewTest() {
        Review result = reviewDAO.getReview(review1.getId());
        assertNotNull(result);
        assertEquals(review1.getText(), result.getText());
        assertEquals(review1.getTrailId(), result.getTrailId());
    }

    @Test
    void getTrailReviewsTest() {
        List<Review> reviews = reviewDAO.getTrailReviews(trail.getId());
        assertEquals(3, reviews.size());
        // First review should be cultural
        assertTrue(reviews.get(0).isCultural());
    }

    @Test
    void deleteReviewTest() {
        reviewDAO.deleteReview(review2);
        assertNull(reviewDAO.getReview(review2.getId()));
    }

    @Test
    void getFilteredTrailReviewsRatingFilterTest() {
        List<String> filters = Arrays.asList("5 Stars", "1 Star");
        List<Review> results = reviewDAO.getFilteredTrailReviews(trail.getId(), filters);
        assertEquals(2, results.size());
        for (Review r : results) {
            assertTrue(r.getRating() == 1 || r.getRating() == 5);
        }
    }

    @Test
    void getFilteredTrailReviewsCulturalFilterTest() {
        List<String> filters = Arrays.asList("Cultural");
        List<Review> results = reviewDAO.getFilteredTrailReviews(trail.getId(), filters);
        assertEquals(1, results.size());
        assertTrue(results.get(0).isCultural());
    }

    @Test
    void getFilteredTrailReviewsAllFilterTest() {
        List<String> filters = Arrays.asList("All");
        List<Review> results = reviewDAO.getFilteredTrailReviews(trail.getId(), filters);
        assertEquals(3, results.size());
    }

    @Test
    void deleteReviewsByTrailIdTest() {
        reviewDAO.deleteReviewsByTrailId(trail.getId());
        List<Review> reviews = reviewDAO.getTrailReviews(trail.getId());
        assertTrue(reviews.isEmpty());
    }

    @Test
    void getReviewNonExistentIdTest() {
        Review r = reviewDAO.getReview(-1);
        assertNull(r);
    }
}
