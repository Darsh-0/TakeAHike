package TakeAHike.Data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class DeletedTrailDAO {
    private final Database database;

    public DeletedTrailDAO(Database database) {
        this.database = database;
    }

    public void markTrailDeleted(int userId, String trailId) {
        String sql = "INSERT OR IGNORE INTO deleted_trails (userId, trailId) VALUES (?, ?)";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, trailId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isTrailDeletedForUser(int userId, String trailId) {
        String sql = "SELECT 1 FROM deleted_trails WHERE userId = ? AND trailId = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, trailId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<String> getDeletedTrailsForUser(int userId) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT trailId FROM deleted_trails WHERE userId = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("trailId"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void restoreTrail(int userId, String trailId) {
        String sql = "DELETE FROM deleted_trails WHERE userId = ? AND trailId = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, trailId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}


