package TakeAHike.Data;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class Accesses the Wishlist table in the database
 */
public class WishlistDAO {
    private static final Logger log = LogManager.getLogger("seng202");
    private final Database database;

    public WishlistDAO(Database database) {
        this.database = database;
    }

    /**
     * This method adds a trail to the Wishlist table with the user's ID
     * @param userId the ID of the current user
     * @param trailId the ID of the trail to be added
     */
    public void addToWishlist(int userId, String trailId) {
        String sql = "INSERT INTO wishlist (userId, trailId) VALUES (?, ?)";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, trailId);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        log.info("New trail inserted into wishlist with user id: " + id);
                    }
                }
            }

        } catch (SQLException sqlException) {
            log.error("Error inserting trail into wishlist: " + sqlException.getMessage());
        }
    }

    /**
     * This method removes a trail from the Wishlist table
     * @param userId the ID of the user who has this trail in their wishlist
     * @param trailId the ID of the trail to be removed
     */
    public void removeFromWishlist(int userId, String trailId) {
        String sql = "DELETE FROM wishlist WHERE userId = ? AND trailId = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setString(2, trailId);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(2);
                        log.info("Trail deleted with id: " + id);
                    }
                }
            }

        } catch (SQLException sqlException) {
            log.error("Error deleting trail from wishlist " + sqlException.getMessage());
        }
    }

    /**
     * This method checks if the user has a trail saved in their wishlist
     * @param userId ID of the user
     * @param trailId ID of the trail to be found
     * @return whether the trail is saved in the wishlist or not
     */
    public boolean containsTrail(int userId, String trailId) {
        String sql = "SELECT 1 FROM wishlist WHERE userId = ? AND trailId = ? LIMIT 1";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, trailId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // true if at least one row found
            }

        } catch (SQLException sqlException) {
            log.error("Error checking wishlist: " + sqlException.getMessage());
        }
        return false;
    }

    /**
     * This method returns the trails in the user's wishlist
     * @param tableName the table from where the trails must be retrieved from
     * @param userId the ID of the user
     * @return a list of trails in the user's wishlist
     */
    public List<Trail> getTrails(String tableName, int userId) {
        List<Trail> trails = new ArrayList<>();
        TrailDAO trailDAO = new TrailDAO(database);
        String sql = "SELECT * FROM wishlist WHERE userId = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String trailId = rs.getString("trailId");
                    Trail trail = trailDAO.getTrail(tableName, trailId, userId, false);
                    if (trail != null) {
                        trails.add(trail);
                    }
                }
                return trails;
            }

        } catch (SQLException sqlException) {
            log.error("Error retrieving wishlist: " + sqlException.getMessage());
        }
        return List.of();
    }
}
