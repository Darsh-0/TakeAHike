package TakeAHike.Data;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.List;

/**
 * This class interacts with the user table in the database
 */
public class UserDAO {
    private static final Logger log = LogManager.getLogger("seng202");
    private final Database database;

    public UserDAO(Database database) {
        this.database = database;
    }

    public void addUser(User user) {
        String sql = "INSERT INTO user (username, password_hash, salt, parentalPassword) VALUES (?, ?, ?, ?)";

        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getSalt());
            stmt.setBoolean(4, user.getParentalPassword() != null && user.getParentalPassword());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0 && user.getId() == null) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        user.setId(id);
                    }
                }
            }

        } catch (SQLException sqlException) {
            log.error("Error inserting user: ", sqlException);
        }
    }


    /**
     * This method checks whether the user is already in the database
     * @param username username of the user
     * @return whether the user is in the database or not
     * @throws SQLException if the SQL retrieval fails for some reason
     */
    public boolean checkUserExists(String username) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM user WHERE username = ?)";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 1;
            }
        } catch (SQLException sqlException) {
            log.error("Error retrieving user: " + sqlException.getMessage());
        }

        return false;
    }

    /**
     * This method returns a User object given the username
     * @param username username of the User
     * @return User
     * @throws SQLException if SQL statement fails for some reason
     */
    public User getUser(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, salt, parentalPassword FROM user WHERE username = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String password = rs.getString("password_hash");
                String salt = rs.getString("salt");
                String uname = rs.getString("username");
                Boolean passwordProtected = rs.getBoolean("parentalPassword");
                return new User(id, uname, password,  salt, passwordProtected);
            }
        }
        return null;
    }

    /**
     * This method gets the password of the current user
     * @param username the username of the current user
     * @return the password of the user
     * @throws SQLException is the SQL statement fails for some reason
     */
    public String getPassword(String username) throws SQLException {
        String sql = "SELECT password_hash FROM user WHERE username = ?";
        try (Connection conn = database.connect();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException sqlException) {
            log.error("Error retrieving password: " + sqlException.getMessage());
        }
        return "";
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM user WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            int affectedRows = stmt.executeUpdate();
            WishlistDAO wishlistDAO = new WishlistDAO(database);
            List<Trail> trails = wishlistDAO.getTrails("trails", userId);
            for (Trail trail : trails) {
                wishlistDAO.removeFromWishlist(userId, trail.getId());
            }

            return affectedRows > 0; // true if a user was deleted

        } catch (SQLException sqlException) {
            log.error("Error deleting user: " + sqlException.getMessage());
        }
        return false;
    }

    public boolean editUser(User user) throws SQLException {
        String sql =  "UPDATE user SET username = ?, password_hash = ? , parentalPassword = ? WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setBoolean(3, user.getParentalPassword());
            stmt.setInt(4, user.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        }  catch (SQLException sqlException) {
            log.error("Error updating user: " + sqlException.getMessage());
        }
        return false;
    }

    public String getSalt(String username) throws SQLException {
        String sql = "SELECT salt FROM user WHERE username = ?";
        try (Connection conn = database.connect();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException sqlException) {
            log.error("Error retrieving salt: " + sqlException.getMessage());
        }
        return "";
    }

    public String getUsernameById(int userId) {
        String sql = "SELECT username FROM user WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("username");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown User";
    }

}
