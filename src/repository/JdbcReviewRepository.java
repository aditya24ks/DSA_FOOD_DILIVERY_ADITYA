package repository;

import database.DatabaseConnection;
import model.Review;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of ReviewRepository.
 */
public class JdbcReviewRepository implements ReviewRepository {

    private Review extractReviewFromResultSet(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setCustomerName(rs.getString("customer_name"));
        r.setRestaurantId(rs.getInt("restaurant_id"));
        int mId = rs.getInt("menu_item_id");
        r.setMenuItemId(rs.wasNull() ? null : mId);
        r.setRating(rs.getDouble("rating"));
        r.setComment(rs.getString("comment"));
        r.setReviewDate(rs.getDate("review_date").toLocalDate());
        return r;
    }

    @Override
    public List<Review> findByRestaurantId(int restaurantId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE restaurant_id = ? AND menu_item_id IS NULL";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractReviewFromResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcReviewRepository.findByRestaurantId: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Review> findByMenuItemId(int menuItemId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE menu_item_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuItemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractReviewFromResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcReviewRepository.findByMenuItemId: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean save(Review review) {
        if (review == null) return false;
        String sql = "INSERT INTO reviews (customer_id, customer_name, restaurant_id, menu_item_id, rating, comment, review_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getCustomerId());
            ps.setString(2, review.getCustomerName());
            ps.setInt(3, review.getRestaurantId());
            if (review.getMenuItemId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, review.getMenuItemId());
            }
            ps.setDouble(5, review.getRating());
            ps.setString(6, review.getComment());
            ps.setDate(7, Date.valueOf(review.getReviewDate()));
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        review.setId(gk.getInt(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcReviewRepository.save: " + e.getMessage());
        }
        return false;
    }
}
