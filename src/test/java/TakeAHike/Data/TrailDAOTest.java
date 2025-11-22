package TakeAHike.Data;

import javafx.collections.FXCollections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TrailDAOTest {
    Database db;
    TrailDAO dao;
    ReviewDAO rdao;
    Trail trail;
    Trail trail2;
    Review review;
    String databaseURL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/testDatabase.db";

    int testUserId = 1;

    @BeforeEach
    void setUp() {
        db = new Database(databaseURL, false);
        dao = new TrailDAO(db);
        rdao = new ReviewDAO(db);

        trail = new Trail("123", "Test trail", "Trail for reviews to reference",
                "Easy", 60, null, null, 1d, -43.53, 172.63, 1d, null, "1hr");
        dao.addTrail(trail, "trails");

        trail2 = new Trail(null, "Test trail 2", "Trail with no id number to test add trail",
                "Easy", 60, null, null, 1d, -43.53, 172.63, null, null, "1hr");
        dao.addTrail(trail2, "trails");

        review = new Review(101, "123", "review", "image", false, "translation", 1, 3 );
        rdao.addReview(review);
    }

    @AfterEach
    void tearDown() {
        try {
            rdao.deleteReview(review);
            dao.restoreDeletedTrail(testUserId, Integer.parseInt(trail.getId()));
            dao.restoreDeletedTrail(testUserId, Integer.parseInt(trail2.getId()));
        } catch (Exception e) {
            System.err.println("Cleanup failed: " + e.getMessage());
        }
    }

    @Test
    public void addTrailTest() {
        dao.addTrail(trail, "trails");
        assertEquals(trail, dao.getTrail("trails", "123", null, false));

        dao.addTrail(trail2, "trails");
        assertEquals(trail2, dao.getTrail("trails", trail2.getId(), null, false));
    }

    @Test
    void getAllTrailsBasicTest() {
        List<Trail> trails = dao.getAllTrails("trails", testUserId);
        assertNotNull(trails);
        assertTrue(trails.size() > 0);
    }

    @Test
    public void getTrailTest() {
        assertEquals(trail, dao.getTrail("trails", "123", null, false));
        assertNull(dao.getTrail("trails", "-1", null, false));
    }

    @Test
    public void deleteTrailTest() {
        dao.markTrailAsDeleted(testUserId, Integer.parseInt(trail.getId()));
        assertNull(dao.getTrail("trails", "123", testUserId, false));

        dao.markTrailAsDeleted(testUserId, Integer.parseInt(trail2.getId()));
        assertNull(dao.getTrail("trails", trail2.getId(), testUserId, false));
    }

    @Test
    public void getAllTrailsWithUserTest() {
        List<Trail> results = dao.getAllTrails("trails", testUserId);
        assertNotNull(results);
        assertTrue(results.size() >= 2);
        assertTrue(results.stream().anyMatch(t -> t.getTrailName().equals("Test trail")));
    }

    @Test
    public void getRandomTrailTest() {
        List<Trail> results = dao.getRandomTrails("trails", testUserId);
        assertNotNull(results);
        results.forEach(trail -> assertNotNull(trail));
        assertEquals(3, results.size());
    }

    @Test
    public void filterTrailsTest() {
        List<Trail> riverTrails = dao.filterTrails("River", "trails", FXCollections.observableArrayList(), null, null, null,
                null, null, FXCollections.observableArrayList(), 0, null, 1);
        assertNotNull(riverTrails);
        assertTrue(riverTrails.stream().allMatch(t -> t.getTrailName().toLowerCase().contains("river") || t.getDescription().toLowerCase().contains("river")));

        List<Trail> easyTrails = dao.filterTrails(null, "trails", FXCollections.observableArrayList("Intermediate"), null, null, null,
                null, null, FXCollections.observableArrayList(), 0, null, 1);
        assertNotNull(easyTrails);
        assertTrue(easyTrails.stream().allMatch(t -> t.getDifficulty().toLowerCase().contains("intermediate")));

        List<Trail> Trails = dao.filterTrails(null, "trails", FXCollections.observableArrayList("Intermediate"), 5.0, 40.0, "Minutes",
                0.0, 15.0, FXCollections.observableArrayList("Auckland", "Canterbury"), 0, null, 1);
        assertNotNull(easyTrails);
        assertTrue(easyTrails.stream().allMatch(t -> t.getDifficulty().toLowerCase().contains("intermediate")));
        assertTrue(Trails.stream().allMatch(t -> t.getDuration() >= 5 && t.getDuration() <= 40));
        assertTrue(Trails.stream().allMatch(t -> t.getDistance() >= 0 && t.getDistance() <= 15));
        assertTrue(Trails.stream().allMatch(t -> t.getRegion().contains("Auckland")|| t.getRegion().contains("Canterbury")));

        List<Trail> childTrails = dao.filterTrails(null, "trails", FXCollections.observableArrayList(), null, null, null, null, null,
                FXCollections.observableArrayList(), 1, null, 1);
        assertNotNull(childTrails);
        assertTrue(childTrails.stream().allMatch(t -> t.getElevation() == null || t.getElevation() <= 150));

    }

    @Test
    void updateTrailTest() {
        Trail original = new Trail("200", "Old Trail", "Old description",
                "Easy", 45, null, null, 2.0, -41.2, 173.0, 150.0, "Canterbury", "45 min");
        dao.addTrail(original, "trails");

        original.setTrailName("Updated Trail");
        original.setDescription("New description after update");
        original.setDifficulty("Intermediate");
        original.setDuration(90);
        original.setDistance(5.5);
        original.setLatitude(-42.5);
        original.setLongitude(171.8);
        original.setElevation(250.0);
        original.setRegion("Otago");

        dao.updateTrail(original);

        Trail updated = dao.getTrail("trails", "200", null, false);
        assertNotNull(updated, "Updated trail should not be null");

        assertEquals("Updated Trail", updated.getTrailName());
        assertEquals("New description after update", updated.getDescription());
        assertEquals("Intermediate", updated.getDifficulty());
        assertEquals(90, updated.getDuration());
        assertEquals(5.5, updated.getDistance());
        assertEquals(-42.5, updated.getLatitude());
        assertEquals(171.8, updated.getLongitude());
        assertEquals(250.0, updated.getElevation());
        assertEquals("Otago", updated.getRegion());

        Trail updatedMaori = dao.getTrail("maoriTrails", "200", null, false);
        if (updatedMaori != null) {
            assertEquals("Updated Trail", updatedMaori.getTrailName());
            assertEquals("New description after update", updatedMaori.getDescription());
        }

        dao.restoreDeletedTrail(testUserId, Integer.parseInt(original.getId()));
    }



}
