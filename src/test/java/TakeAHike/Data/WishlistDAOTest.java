package TakeAHike.Data;

import TakeAHike.Services.PasswordHasher;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class WishlistDAOTest {

    static Database db;
    static WishlistDAO wishlistDAO;
    static TrailDAO trailDAO;
    static UserDAO userDAO;

    static Trail trail1;
    static Trail trail2;
    static User user1;
    static User user2;


    @BeforeAll
    static void setup() throws Exception {
        String databaseURL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/testDatabase.db";
        db = new Database(databaseURL, false);

        wishlistDAO = new WishlistDAO(db);
        trailDAO = new TrailDAO(db);
        userDAO = new UserDAO(db);

        trail1 = new Trail("trail1", "Test Trail 1", "Description 1", "Easy", 60, null, null, 1d, -43.53, 172.63, 1d, null, "1 hr");
        trail2 = new Trail("trail2", "Test Trail 2", "Description 2", "Easy", 60, null, null, 1d, -43.53, 172.63, null, null, "1 hr");
        trailDAO.addTrail(trail1, "trails");
        trailDAO.addTrail(trail2, "trails");

        String[] hash1 = PasswordHasher.hashPassword("password", null);
        user1 = new User(null, "user1_" + System.currentTimeMillis(), hash1[0], hash1[1], true);
        userDAO.addUser(user1);

        String[] hash2 = PasswordHasher.hashPassword("password", null);
        user2 = new User(null, "user2_" + System.currentTimeMillis(), hash2[0], hash2[1], true);
        userDAO.addUser(user2);

        wishlistDAO.addToWishlist(user1.getId(), trail1.getId());
    }

    @AfterEach
    void cleanWishlist() {
        wishlistDAO.removeFromWishlist(user1.getId(), trail1.getId());
        wishlistDAO.removeFromWishlist(user1.getId(), trail2.getId());
    }

    @AfterAll
    static void teardown() {
        trailDAO.deleteTrail("trails", trail1.getId());
        trailDAO.deleteTrail("trails", trail2.getId());
        wishlistDAO.removeFromWishlist(user1.getId(), trail1.getId());
        wishlistDAO.removeFromWishlist(user1.getId(), trail2.getId());
    }

    @Test
    void addToWishlistTest() {
        wishlistDAO.addToWishlist(user1.getId(), trail2.getId());
        assertTrue(wishlistDAO.containsTrail(user1.getId(), trail2.getId()));
    }

    @Test
    void removeFromWishlistTest() {
        wishlistDAO.addToWishlist(user1.getId(), trail2.getId());
        wishlistDAO.removeFromWishlist(user1.getId(), trail2.getId());
        assertFalse(wishlistDAO.containsTrail(user1.getId(), trail2.getId()));
    }

    @Test
    void containsTrailTest() {
        assertTrue(wishlistDAO.containsTrail(user1.getId(), trail1.getId()));
        assertFalse(wishlistDAO.containsTrail(user1.getId(), trail2.getId()));
    }

    @Test
    void getTrailsTest() {
        assertNotNull(wishlistDAO.getTrails("trails", user1.getId()));
        assertTrue(wishlistDAO.getTrails("trails", user2.getId()).isEmpty());
    }
}
