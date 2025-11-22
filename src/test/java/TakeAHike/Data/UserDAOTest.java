package TakeAHike.Data;

import org.junit.jupiter.api.*;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserDAOTest {

    Database database;
    UserDAO userDAO;
    User user1;
    User user2;

    @BeforeAll
    void initDatabase() throws SQLException {
        // Create a fresh test database file
        String databaseURL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/testDatabase.db";
        database = new Database(databaseURL, false);
        userDAO = new UserDAO(database);

        // Initialize users (IDs null initially)
        user1 = new User(null, "username1", "password1", "salt1", true);
        user2 = new User(null, "username2", "password2", "salt2", true);
    }

    @BeforeEach
    void setupEach() throws SQLException {
        // Ensure user1 exists before each test
        if (user1.getId() == null || !userDAO.checkUserExists(user1.getUsername())) {
            userDAO.addUser(user1);
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up users
        if (user1.getId() != null) userDAO.deleteUser(user1.getId());
        if (user2.getId() != null) userDAO.deleteUser(user2.getId());

        // Reset IDs to null for next test
        user1.setId(null);
        user2.setId(null);
    }

    @Test
    void addUserTest() throws SQLException {
        assertFalse(userDAO.checkUserExists(user2.getUsername()));
        userDAO.addUser(user2);
        assertTrue(userDAO.checkUserExists(user2.getUsername()));
        assertNotNull(user2.getId());
    }

    @Test
    void checkUserExistsTest() throws SQLException {
        assertTrue(userDAO.checkUserExists(user1.getUsername()));
        assertFalse(userDAO.checkUserExists("nonexistentUser"));
    }

    @Test
    void getUserTest() throws SQLException {
        User retrieved = userDAO.getUser(user1.getUsername());
        assertNotNull(retrieved);
        assertEquals(user1.getUsername(), retrieved.getUsername());
        assertEquals(user1.getPassword(), retrieved.getPassword());
        assertEquals(user1.getSalt(), retrieved.getSalt());

        assertNull(userDAO.getUser("nonexistentUser"));
    }

    @Test
    void getPasswordTest() throws SQLException {
        assertEquals(user1.getPassword(), userDAO.getPassword(user1.getUsername()));
        assertEquals("", userDAO.getPassword("nonexistentUser"));
    }

    @Test
    void getSaltTest() throws SQLException {
        assertEquals(user1.getSalt(), userDAO.getSalt(user1.getUsername()));
        assertEquals("", userDAO.getSalt("nonexistentUser"));
    }

    @Test
    void deleteUserTest() throws SQLException {
        User temp = new User(null, "tempUser", "tempPass", "saltTemp", true);
        userDAO.addUser(temp);
        assertNotNull(temp.getId());
        assertTrue(userDAO.deleteUser(temp.getId()));

        // Try deleting non-existent user
        assertFalse(userDAO.deleteUser(9999999));
    }

    @Test
    void editUserTest() throws SQLException {
        assertTrue(userDAO.checkUserExists(user1.getUsername()));

        user1.setUsername("NewUsername");
        user1.setPassword("newPassword");
        userDAO.editUser(user1);

        assertTrue(userDAO.checkUserExists("NewUsername"));
        assertFalse(userDAO.checkUserExists("username1"));

        // Reset username and password
        user1.setUsername("username1");
        user1.setPassword("password1");
        userDAO.editUser(user1);
    }

    @Test
    void getUsernameByIdTest() {
        assertEquals(user1.getUsername(), userDAO.getUsernameById(user1.getId()));
        assertEquals("Unknown User", userDAO.getUsernameById(9999999));
    }

    @Test
    void addMultipleUsersTest() throws SQLException {
        userDAO.addUser(user2);
        assertTrue(userDAO.checkUserExists(user1.getUsername()));
        assertTrue(userDAO.checkUserExists(user2.getUsername()));

        assertNotEquals(user1.getId(), user2.getId());
    }
}
