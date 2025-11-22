package TakeAHike.Data;


import org.junit.jupiter.api.*;
import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    private static final String testUrl = "jdbc:sqlite:test_database.db";
    private Database db;

    @BeforeEach
    void setUp() {
        // Delete any leftover test database before each test
        File f = new File("test_database.db");
        if (f.exists()) f.delete();

        db = new Database(testUrl, true);
    }

    @AfterEach
    void tearDown() {
        File f = new File("test_database.db");
        if (f.exists()) f.delete();
    }

    @Test
    void testDatabaseFileIsCreated() {
        File f = new File("test_database.db");
        assertTrue(f.exists(), "Database file should be created on initialization");
    }

    @Test
    void testConnectReturnsValidConnection() {
        try (Connection conn = db.connect()) {
            assertNotNull(conn, "Connection should not be null");
            assertTrue(conn.isValid(2), "Connection should be valid");
        } catch (Exception e) {
            fail("Connection failed: " + e.getMessage());
        }
    }

    @Test
    void testRunSqlCreatesTable() {
        db.runSql("CREATE TABLE IF NOT EXISTS test_table (id INTEGER PRIMARY KEY, name TEXT);");

        try (Connection conn = db.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='test_table';")) {

            assertTrue(rs.next(), "test_table should exist in the database");
        } catch (Exception e) {
            fail("Error checking for table: " + e.getMessage());
        }
    }

    @Test
    void testCreateDefaultTablesCreatesExpectedTables() {
        db.createDefaultTables();

        try (Connection conn = db.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {

            boolean foundTrails = false;
            boolean foundReviews = false;
            while (rs.next()) {
                String name = rs.getString("name");
                if (name.equalsIgnoreCase("trails")) foundTrails = true;
                if (name.equalsIgnoreCase("reviews")) foundReviews = true;
            }

            assertTrue(foundTrails, "Default 'trails' table should be created");
            assertTrue(foundReviews, "Default 'reviews' table should be created");
        } catch (Exception e) {
            fail("Error verifying default tables: " + e.getMessage());
        }
    }

    @Test
    void testInvalidUrlThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                new Database("invalid_url", true));
        assertTrue(exception.getMessage().contains("Invalid SQLite URL"));
    }
}
