package TakeAHike.Data;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeletedTrailDAOTest {

    static Database testDatabase;
    static DeletedTrailDAO deletedTrailDAO;

    static String databaseURL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/testDatabase.db";

    @BeforeAll
    static void setupDatabase() {
        testDatabase = new Database(databaseURL, false);
        deletedTrailDAO = new DeletedTrailDAO(testDatabase);

        try (Connection conn = testDatabase.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS deleted_trails (" +
                    "userId INTEGER NOT NULL," +
                    "trailId TEXT NOT NULL," +
                    "PRIMARY KEY(userId, trailId))");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("Failed to set up test database");
        }
    }

    @BeforeEach
    void clearTable() {
        // Clear table before each test
        try (Connection conn = testDatabase.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM deleted_trails");
        } catch (SQLException e) {
            e.printStackTrace();
            fail("Failed to clear table");
        }
    }

    @Test
    void testMarkTrailDeletedAndIsTrailDeletedForUser() {
        int userId = 1;
        String trailId = "trail_123";

        assertFalse(deletedTrailDAO.isTrailDeletedForUser(userId, trailId));

        deletedTrailDAO.markTrailDeleted(userId, trailId);

        assertTrue(deletedTrailDAO.isTrailDeletedForUser(userId, trailId));
    }

    @Test
    void testGetDeletedTrailsForUser() {
        int userId = 2;
        String trail1 = "trailA";
        String trail2 = "trailB";

        deletedTrailDAO.markTrailDeleted(userId, trail1);
        deletedTrailDAO.markTrailDeleted(userId, trail2);

        List<String> deleted = deletedTrailDAO.getDeletedTrailsForUser(userId);
        assertEquals(2, deleted.size());
        assertTrue(deleted.contains(trail1));
        assertTrue(deleted.contains(trail2));
    }

    @Test
    void testRestoreTrail() {
        int userId = 3;
        String trailId = "trailX";

        deletedTrailDAO.markTrailDeleted(userId, trailId);
        assertTrue(deletedTrailDAO.isTrailDeletedForUser(userId, trailId));

        deletedTrailDAO.restoreTrail(userId, trailId);
        assertFalse(deletedTrailDAO.isTrailDeletedForUser(userId, trailId));
    }

    @Test
    void testMarkTrailDeletedIdempotent() {
        int userId = 4;
        String trailId = "trailY";

        deletedTrailDAO.markTrailDeleted(userId, trailId);
        deletedTrailDAO.markTrailDeleted(userId, trailId); // second call should do nothing / not fail

        List<String> deleted = deletedTrailDAO.getDeletedTrailsForUser(userId);
        assertEquals(1, deleted.size());
        assertEquals(trailId, deleted.get(0));
    }
}
