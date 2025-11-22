package TakeAHike.Data;

import java.util.*;
import com.esri.arcgisruntime.geometry.SpatialReferences;
import javafx.collections.ObservableList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.esri.arcgisruntime.geometry.Point;
import java.sql.*;

/**
 * Data Access Object for managing Trail objects in the database.
 * Provides methods to add, retrieve, and filter trails.
 */
public class TrailDAO {
    private static final Logger log = LogManager.getLogger("seng202");
    private final Database database;
    private final ReviewDAO reviewDAO;
    private final DataManager dataManager = new DataManager();

    public TrailDAO(Database database) {
        this.database = database;
        reviewDAO = new ReviewDAO(database);
    }
    /**
     * Adds a trail to the specified database table.
     * @param trail The Trail object to add.
     * @param tableName Name of the database table to insert into.
     */
    public void addTrail(Trail trail, String tableName) {
        String sql;
        if (trail.getId() == null) {
            sql = "INSERT INTO " + tableName + " (name, description, difficulty, duration, image, webpage, distance, latitude, longitude, elevation, region, durationString) values (?,?,?,?,?,?,?,?,?,?,?,?)";
        } else {
            sql = "INSERT INTO " + tableName+" (id, name, description, difficulty, duration, image, webpage, distance, latitude, longitude, elevation, region, durationString) values (?,?,?,?,?,?,?,?,?,?, ?,?, ?)";
        }
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            if (trail.getId() != null) {
                stmt.setString(i, trail.getId());
                i++;
            }
            stmt.setString(i++, trail.getTrailName());
            stmt.setString(i++, trail.getDescription());
            stmt.setString(i++, trail.getDifficulty());
            stmt.setString(i++, String.valueOf(trail.getDuration()));
            stmt.setString(i++, trail.getImage());
            stmt.setString(i++, trail.getWebpageUrl());
            stmt.setString(i++, String.valueOf(trail.getDistance()));
            stmt.setString(i++, String.valueOf(trail.getLatitude()));
            stmt.setString(i++, String.valueOf(trail.getLongitude()));
            stmt.setString(i++, String.valueOf(trail.getElevation()));
            stmt.setString(i++, trail.getRegion());
            stmt.setString(i, trail.getDurationString());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        trail.setId(String.valueOf(id));
                    }
                }
            }
        } catch (SQLException sqlException) {
            log.error(sqlException.getMessage());
        }
    }

    /**
     * Adds multiple trails to the database from CSV files.
     * Supports both English and Māori trail CSVs.
     * @param filename CSV file containing English trails.
     * @param maoriFilename CSV file containing Māori trails.
     */
    public void addTrailsFromCSV(String filename, String maoriFilename) {
        List<Trail> trails = dataManager.loadFileAsTrails("Data/" + filename);
        List<Trail> maoriTrails = dataManager.loadFileAsTrails("Data/" + maoriFilename);
        for (int j = 0; j < trails.size(); j++) {
            addTrail(trails.get(j), "trails");
            if (j < maoriTrails.size()) {
                addTrail(maoriTrails.get(j), "maoriTrails");
            }
        }
    }

    /**
     * Retrieves all trails from a specified table.
     * Optionally excludes trails deleted by a specific user.
     * @param tableName The database table to query.
     * @param userId Optional user ID to exclude deleted trails.
     * @return List of Trail objects retrieved from the database.
     */
    public List<Trail> getAllTrails(String tableName, Integer userId) {
        List<Trail> trails = new ArrayList<>();
        String sql = "SELECT * FROM " + tableName;

        if (userId != null) {
            sql += " WHERE id NOT IN (SELECT trailId FROM deleted_trails WHERE userId = ?)";
        }

        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            queryTrails(trails, rs);

        } catch (SQLException error) {
            log.error("Error fetching trails for user {}: {}", userId, error.getMessage());
        }
        return trails;
    }

    /**
     * Filters trails based on search keywords, difficulty, duration, distance, region,
     * child-friendliness, and sorting preferences.
     * @param search Keywords to search in trail name, description, or region.
     * @param tableName Database table to query.
     * @param difficulty List of difficulty levels to filter by.
     * @param lowerDuration Minimum duration filter.
     * @param higherDuration Maximum duration filter.
     * @param durationUnit Unit for duration (Minutes, Hours, Days).
     * @param lowerDistance Minimum distance filter.
     * @param higherDistance Maximum distance filter.
     * @param region List of regions to filter by.
     * @param childFlag Child-friendliness level (0 for none).
     * @param sort List of sorting options.
     * @param userId Optional user ID to exclude deleted trails.
     * @return List of Trail objects matching the filter criteria.
     */
    public List<Trail> filterTrails(String search, String tableName,
                                    ObservableList<String> difficulty, Double lowerDuration, Double higherDuration, String durationUnit,
                                    Double lowerDistance, Double higherDistance, ObservableList<String> region, int childFlag, List<String> sort, Integer userId) {

        List<Trail> filteredTrails = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + tableName + " WHERE 1=1");

        if (userId != null) {
            sql.append(" AND id NOT IN (SELECT trailId FROM deleted_trails WHERE userId = ?)");
            params.add(userId);
        }

        // Keyword search (multi-word AND search), now including region
        searchFilter(search, sql, params);

        // Difficulty filter
        difficultyFilter(difficulty, sql, params);

        // Distance filter
        distanceFilter(lowerDistance, higherDistance, sql, params);

        // region filter
        regionFilter(region, sql, params);

        // duration filter
        durationFilter(lowerDuration, higherDuration, durationUnit, sql, params);

        //checks suitable elevation for age group
        elevationFilter(childFlag, sql);

        // orders query
        sort(childFlag, sort, sql);

        try (Connection conn = database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = pstmt.executeQuery();
            queryTrails(filteredTrails, rs);
        } catch (SQLException e) {
            System.out.println("Error filtering trails: " + e.getMessage());
        }
        return filteredTrails;
    }

    /**
     * Adds SQL conditions for keyword search on name, description, region, and difficulty.
     * @param search The search keywords.
     * @param sql The StringBuilder containing the SQL query.
     * @param params The list of parameters for the prepared statement.
     */
    private static void searchFilter(String search, StringBuilder sql, List<Object> params) {
        if (search != null && !search.trim().isEmpty()) {
            String[] keywords = search.trim().toLowerCase().split("\\s+");
            for (String keyword : keywords) {
                sql.append(" AND (LOWER(name) LIKE ? OR LOWER(description) LIKE ? OR LOWER(region) LIKE ? OR LOWER(difficulty) LIKE ?)");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
        }
    }

    /**
     * Adds SQL conditions to filter trails by difficulty.
     * @param difficulty List of difficulty levels.
     * @param sql The StringBuilder containing the SQL query.
     * @param params The list of parameters for the prepared statement.
     */
    private static void difficultyFilter(ObservableList<String> difficulty, StringBuilder sql, List<Object> params) {
        if (difficulty != null && !difficulty.isEmpty()) {
            // (difficulty LIKE ? OR difficulty LIKE ? ...)
            List<String> likeConditions = new ArrayList<>();
            for (int i = 0; i < difficulty.size(); i++) {
                likeConditions.add("difficulty LIKE ?");
            }
            sql.append(" AND (").append(String.join(" OR ", likeConditions)).append(")");
            for (String d : difficulty) {
                params.add("%" + d + "%");
            }
        }
    }

    /**
     * Adds SQL conditions to filter trails by distance range.
     * @param lowerDistance Minimum distance.
     * @param higherDistance Maximum distance.
     * @param sql The StringBuilder containing the SQL query.
     * @param params The list of parameters for the prepared statement.
     */
    private static void distanceFilter(Double lowerDistance, Double higherDistance, StringBuilder sql, List<Object> params) {
        if (lowerDistance != null && higherDistance != null) {
            sql.append(" AND distance BETWEEN ? AND ?");
            params.add(lowerDistance);
            params.add(higherDistance);
        }
    }

    /**
     * Adds SQL conditions to filter trails by region.
     * @param region List of regions.
     * @param sql The StringBuilder containing the SQL query.
     * @param params The list of parameters for the prepared statement.
     */
    private static void regionFilter(ObservableList<String> region, StringBuilder sql, List<Object> params) {
        if (region != null && !region.isEmpty()) {
            String placeholders = String.join(", ",
                    Collections.nCopies(region.size(), "?"));
            sql.append(" AND region IN (" + placeholders + ")");
            // Add all list elements to params
            params.addAll(region);
        }
    }

    /**
     * Adds SQL conditions to filter trails by duration.
     * @param lowerDuration Minimum duration.
     * @param higherDuration Maximum duration.
     * @param durationUnit Unit of duration (Minutes, Hours, Days).
     * @param sql The StringBuilder containing the SQL query.
     * @param params The list of parameters for the prepared statement.
     */
    private static void durationFilter(Double lowerDuration, Double higherDuration, String durationUnit, StringBuilder sql, List<Object> params) {
        if (durationUnit != null && lowerDuration != null && higherDuration != null) {
            int i = 1;
            if (durationUnit.equals("Hours") || durationUnit.equals("Ngā hāora")) {
                i *= 60;
            } else if (durationUnit.equals("Days") || durationUnit.equals("Ngā rā")) {
                i *= 24*60;
            }
            sql.append(" AND duration BETWEEN ? AND ?");
            params.add(lowerDuration *i);
            params.add(higherDuration *i);
        }
    }

    /**
     * Adds SQL conditions to filter trails by child-friendly elevation limits.
     * @param childFlag Level of child-friendliness (0 = none, 1-4 = increasing elevation limits).
     * @param sql The StringBuilder containing the SQL query.
     */
    private static void elevationFilter(int childFlag, StringBuilder sql) {
        if (childFlag == 1) {
            sql.append(" AND (elevation <= 150 OR elevation IS NULL)");
        } else if (childFlag == 2) {
            sql.append(" AND (elevation <= 300 OR elevation IS NULL)");
        } else if (childFlag == 3) {
            sql.append(" AND (elevation <= 500 OR elevation IS NULL)");
        }else if (childFlag == 4) {
            sql.append(" AND (elevation <= 700 OR elevation IS NULL)");
        }
    }

    /**
     * Adds ORDER BY clauses to the SQL query based on sorting and child-friendliness.
     * @param childFlag Child-friendliness level.
     * @param sort List of sorting fields (e.g., "difficulty DESC").
     * @param sql The StringBuilder containing the SQL query.
     */

    private static void sort(int childFlag, List<String> sort, StringBuilder sql) {
        String childFriendly = "(description LIKE '%family%' OR description LIKE '%kid%' OR description LIKE '%child%') DESC";
        String difficultyOrder = "(CASE " +
                "WHEN difficulty LIKE '%Easiest%' THEN 1 " +
                "WHEN difficulty LIKE '%Easy%' THEN 2 " +
                "WHEN difficulty LIKE '%Intermediate%' THEN 3 " +
                "WHEN difficulty LIKE '%Advanced%' THEN 4 " +
                "WHEN difficulty LIKE '%Expert%' THEN 5 " +
                "ELSE 6 END) ";
        if (childFlag > 0 && sort == null) {
            sql.append(" ORDER by " + childFriendly);
        } else if (sort != null){
            sql.append(" ORDER by ");
            boolean first = true;
            if (childFlag > 0) {
                sql.append(childFriendly);
                first = false;
            }
            for (String s : sort) {
                if (!first) sql.append(", ");
                first = false;

                if (s.contains("difficulty")) {
                    sql.append(difficultyOrder);
                    if (s.contains("DESC")) {sql.append(" DESC");}
                } else {
                    sql.append(s);
                }
            }
        }
    }

    /**
     * Creates a trail object for each result from a Query and adds is to a list
     * @param filteredTrails the list to add the trails to
     * @param rs the result set
     * @throws SQLException if a database access occurs
     */
    private void queryTrails(List<Trail> filteredTrails, ResultSet rs) throws SQLException {
        while (rs.next()) {
            filteredTrails.add(new Trail(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("difficulty"),
                    rs.getInt("duration"),
                    rs.getString("image"),
                    rs.getString("webpage"),
                    rs.getDouble("distance"),
                    rs.getDouble("latitude"),
                    rs.getDouble("longitude"),
                    rs.getDouble("elevation"),
                    rs.getString("region"),
                    rs.getString("durationString")
            ));
        }
    }

    /**
     * Gets trail identified by its id
     * @param id id number of required trail
     * @return the trail with the specified id number
     */
    public Trail getTrail(String tableName, String id, Integer userId, boolean includeDeleted) {
        List<Trail> trails = new ArrayList<>();
        String sql = "SELECT * FROM " + tableName + " WHERE id = ?";

        if (userId != null && !includeDeleted) {
            sql += " AND id NOT IN (SELECT trailId FROM deleted_trails WHERE userId = ?)";
        }

        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, id);
            if (userId != null && !includeDeleted) stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            queryTrails(trails, rs);

        } catch (SQLException error) {
            log.error("Error fetching trail {} for user {}: {}", id, userId, error.getMessage());
        }

        return trails.isEmpty() ? null : trails.get(0);
    }

    /**
     * Permanently deletes a trail from the specified table.
     * This completely removes it from the database (not just marks it as deleted).
     *
     * @param tableName The table the trail belongs to (e.g., "trails" or "maoriTrails")
     * @param trailId   The ID of the trail to delete
     * @return true if the trail was successfully deleted, false otherwise
     */
    public boolean deleteTrail(String tableName, String trailId) {
        String sql = "DELETE FROM " + tableName + " WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, trailId);
            int affectedRows = stmt.executeUpdate();

            reviewDAO.deleteReviewsByTrailId(trailId);

            if (affectedRows > 0) {
                log.info("Trail {} permanently deleted from table {}", trailId, tableName);
                return true;
            } else {
                log.warn("No trail found with ID {} in table {}", trailId, tableName);
            }

        } catch (SQLException e) {
            log.error("Error permanently deleting trail {} from {}: {}", trailId, tableName, e.getMessage());
        }
        return false;
    }



    /**
     * Retrieves all trail IDs with their corresponding latitude and longitude
     * @return Map of trail ID to Point (longitude, latitude)
     */
    public Map<Integer, Map<String, Object>> getTrailCoordinates() {
        Map<Integer, Map<String, Object>> coords = new HashMap<>();

        String sql = "SELECT id, latitude, longitude, difficulty FROM trails";

        try (Connection conn = database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                double latitude = rs.getDouble("latitude");
                double longitude = rs.getDouble("longitude");
                String difficulty = rs.getString("difficulty");

                Point point = new Point(longitude, latitude, SpatialReferences.getWgs84());

                Map<String, Object> data = new HashMap<>();
                data.put("location", point);
                data.put("difficulty", difficulty);

                coords.put(id, data);
            }

        } catch (SQLException e) {
            log.error("Error fetching trail coordinates: {}", e.getMessage());
        }

        return coords;
    }

    /**
     * This method returns three random trails
     * @param tableName The table from where the trails are retrieved
     * @return A list of Trails
     */
    public List<Trail> getRandomTrails(String tableName, Integer userId) {
        List<Trail> randomTrails = new ArrayList<>();

        String sql = "SELECT * FROM " + tableName;

        if (userId != null) {
            sql += " WHERE id NOT IN (SELECT trailId FROM deleted_trails WHERE userId = ?)";
        }

        sql += " ORDER BY RANDOM() LIMIT 3";

        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            queryTrails(randomTrails, rs);

        } catch (SQLException e) {
            log.error("Error fetching random trails: {}", e.getMessage());
        }

        return randomTrails; // Could be less than 3 if table has fewer rows
    }


    /**
     * Marks a trail as deleted (hidden) for a specific user.
     * @param userId ID of the user
     * @param trailId ID of the trail to hide
     */
    public void markTrailAsDeleted(int userId, int trailId) {
        String sql = "INSERT OR IGNORE INTO deleted_trails (userId, trailId) VALUES (?, ?)";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, trailId);
            stmt.executeUpdate();

            WishlistDAO wishlistDAO = new WishlistDAO(database);
            wishlistDAO.removeFromWishlist(userId, String.valueOf(trailId));

        } catch (SQLException e) {
            log.error("Error marking trail as deleted: {}", e.getMessage());
        }
    }

    /**
     * Restores a previously deleted trail for a user.
     * @param userId ID of the user
     * @param trailId ID of the trail to restore
     */
    public void restoreDeletedTrail(int userId, int trailId) {
        String sql = "DELETE FROM deleted_trails WHERE userId = ? AND trailId = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, trailId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error restoring deleted trail: {}", e.getMessage());
        }
    }

    /**
     * Updates an existing trail in both the English and Māori trail tables.
     */
    public void updateTrail(Trail trail) {
        String updateSQL = "UPDATE trails SET name = ?, description = ?, difficulty = ?, duration = ?, durationString = ?, image = ?, distance = ?, latitude = ?, longitude = ?, elevation = ?, region = ? WHERE id = ?";

        try (Connection conn = database.connect();
             PreparedStatement pstmt = conn.prepareStatement(updateSQL)) {

            pstmt.setString(1, trail.getTrailName());
            pstmt.setString(2, trail.getDescription());
            pstmt.setString(3, trail.getDifficulty());
            pstmt.setDouble(4, trail.getDuration());
            pstmt.setString(5, trail.getDurationString());
            pstmt.setString(6, trail.getImage());
            pstmt.setDouble(7, trail.getDistance());
            pstmt.setDouble(8, trail.getLatitude());
            pstmt.setDouble(9, trail.getLongitude());
            pstmt.setDouble(10, trail.getElevation());
            pstmt.setString(11, trail.getRegion());
            pstmt.setInt(12, Integer.parseInt(trail.getId()));

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (Connection conn = database.connect();
             PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE maoritrails SET name = ?, description = ?, difficulty = ?, duration = ?, durationString = ?, image = ?, distance = ?, latitude = ?, longitude = ?, elevation = ?, region = ? WHERE id = ?"
             )) {

            pstmt.setString(1, trail.getTrailName());
            pstmt.setString(2, trail.getDescription());
            pstmt.setString(3, trail.getDifficulty());
            pstmt.setDouble(4, trail.getDuration());
            pstmt.setString(5, trail.getDurationString());
            pstmt.setString(6, trail.getImage());
            pstmt.setDouble(7, trail.getDistance());
            pstmt.setDouble(8, trail.getLatitude());
            pstmt.setDouble(9, trail.getLongitude());
            pstmt.setDouble(10, trail.getElevation());
            pstmt.setString(11, trail.getRegion());
            pstmt.setInt(12, Integer.parseInt(trail.getId()));

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Māori trail update failed (may not exist): " + e.getMessage());
        }
    }

}
