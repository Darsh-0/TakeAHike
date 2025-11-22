package TakeAHike.Data;
import java.util.List;
import java.util.ArrayList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;

public class ReviewDAO {
    private static final Logger log = LogManager.getLogger("seng202");
    Database database;

    /**
     * Initialises reviewDAO
     * @param database the database the DAO uses
     */
    public ReviewDAO(Database database) {
        this.database = database;
    }

    /**
     * Adds review into database
     * @param review to be added into the reviews table
     */
    public void addReview(Review review) {
        String sql = "INSERT INTO reviews (review, translation, isCultural, images, trailID, rating, userId) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, review.getText());
            stmt.setString(2, review.getTranslation());
            stmt.setBoolean(3, review.isCultural());
            stmt.setString(4, review.getImageUrls());
            stmt.setString(5, review.getTrailId());
            stmt.setInt(6, review.getRating());
            stmt.setInt(7, review.getUserId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        review.setId(id);
                    }
                }
            }

        } catch (SQLException sqlException) {
            log.error(sqlException.getMessage());
        }
    }

    /**
     * Deletes review into database
     * @param review to be deleted from the reviews table
     */
    public void deleteReview(Review review) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, String.valueOf(review.getId()));
            stmt.executeUpdate();
        } catch (SQLException sqlException) {
            log.error(sqlException.getMessage());
        }
    }

    /**
     * Returns a list of reviews for a specified trail
     * @param id of the trail to get reviews for
     */
    public List<Review> getTrailReviews(String id) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE trailID = ? ORDER BY isCultural DESC;";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                            rs.getInt("id"),
                            id,
                            rs.getString("review"),
                            rs.getString("images"),
                            rs.getBoolean("isCultural"),
                            rs.getString("translation"),
                            rs.getInt("rating"),
                            rs.getInt("userId")
                    ));
                }
            }
        } catch (SQLException sqlException) {
            log.error(sqlException.getMessage());
        }
        return reviews;
    }

    /**
     * Gets a review by its id
     * @param id of the review
     * @return the review object
     */
    public Review getReview(int id) {
        String sql = "SELECT * FROM reviews WHERE id = ?";
        Review review = null;
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    review = new Review(
                            rs.getInt("id"),
                            rs.getString("trailID"),
                            rs.getString("review"),
                            rs.getString("images"),
                            rs.getBoolean("isCultural"),
                            rs.getString("translation"),
                            rs.getInt("rating"),
                            rs.getInt("userId")
                    );
                }
            }
        } catch (SQLException sqlException) {
            log.error(sqlException.getMessage());
        }
        return review;
    }

    public List<Review> getFilteredTrailReviews(String trailId, List<String> filters) {
        List<Review> reviews = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM reviews WHERE trailID = ?");

        List<Object> params = new ArrayList<>();
        params.add(trailId);

        List<Integer> ratingFilters = new ArrayList<>();
        boolean filterCultural = false;
        boolean filterAll = false;

        for (String filter : filters) {
            switch (filter) {
                case "Katoa", "All":
                    filterAll = true;
                    break;
                case "Cultural", "Tikanga":
                    filterCultural = true;
                    break;
                case "1 Star", "1 whetū": ratingFilters.add(1); break;
                case "2 Stars", "2 whetū": ratingFilters.add(2); break;
                case "3 Stars", "3 whetū": ratingFilters.add(3); break;
                case "4 Stars", "4 whetū": ratingFilters.add(4); break;
                case "5 Stars", "5 whetū": ratingFilters.add(5); break;
            }
        }

        if (!filterAll && !ratingFilters.isEmpty()) {
            sql.append(" AND rating IN (");
            sql.append("?,".repeat(ratingFilters.size()));
            sql.setLength(sql.length() - 1);
            sql.append(")");
            params.addAll(ratingFilters);
        }

        if (filterCultural) {
            sql.append(" AND isCultural = 1");
        }

        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) param);
                } else {
                    stmt.setString(i + 1, param.toString());
                }
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                            rs.getInt("id"),
                            rs.getString("trailID"),
                            rs.getString("review"),
                            rs.getString("images"),
                            rs.getBoolean("isCultural"),
                            rs.getString("translation"),
                            rs.getInt("rating"),
                            rs.getInt("userId")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    /**
     * Deletes all reviews linked to a specific trail.
     * Called when a trail is permanently deleted.
     *
     * @param trailId The ID of the trail whose reviews should be deleted.
     */
    public void deleteReviewsByTrailId(String trailId) {
        String sql = "DELETE FROM reviews WHERE trailID = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, trailId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error deleting reviews for trail {}: {}", trailId, e.getMessage());
        }
    }


}
