package repository;

import database.DatabaseConnection;
import model.Restaurant;
import enums.CuisineType;
import enums.RestaurantStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of RestaurantRepository.
 */
public class JdbcRestaurantRepository implements RestaurantRepository {

    private Restaurant extractRestaurantFromResultSet(ResultSet rs) throws SQLException {
        Restaurant r = new Restaurant(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("address"),
            CuisineType.valueOf(rs.getString("cuisine")),
            rs.getInt("owner_id"),
            rs.getDouble("latitude"),
            rs.getDouble("longitude")
        );
        r.setRating(rs.getDouble("rating"));
        r.setStatus(RestaurantStatus.valueOf(rs.getString("status")));
        return r;
    }

    @Override
    public Restaurant findById(int id) {
        String sql = "SELECT * FROM restaurants WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractRestaurantFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcRestaurantRepository.findById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Restaurant> findAll() {
        List<Restaurant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractRestaurantFromResultSet(rs));
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcRestaurantRepository.findAll: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean save(Restaurant r) {
        if (r == null) return false;
        String sqlInsert = "INSERT INTO restaurants (name, address, cuisine, rating, status, owner_id, latitude, longitude) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE restaurants SET name = ?, address = ?, cuisine = ?, rating = ?, status = ?, owner_id = ?, latitude = ?, longitude = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            if (r.getId() == 0) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, r.getName());
                    ps.setString(2, r.getAddress());
                    ps.setString(3, r.getCuisine().name());
                    ps.setDouble(4, r.getRating());
                    ps.setString(5, r.getStatus().name());
                    ps.setInt(6, r.getOwnerId());
                    ps.setDouble(7, r.getLatitude());
                    ps.setDouble(8, r.getLongitude());
                    
                    int affected = ps.executeUpdate();
                    if (affected > 0) {
                        try (ResultSet gk = ps.getGeneratedKeys()) {
                            if (gk.next()) {
                                r.setId(gk.getInt(1));
                            }
                        }
                        return true;
                    }
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, r.getName());
                    ps.setString(2, r.getAddress());
                    ps.setString(3, r.getCuisine().name());
                    ps.setDouble(4, r.getRating());
                    ps.setString(5, r.getStatus().name());
                    ps.setInt(6, r.getOwnerId());
                    ps.setDouble(7, r.getLatitude());
                    ps.setDouble(8, r.getLongitude());
                    ps.setInt(9, r.getId());
                    return ps.executeUpdate() > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcRestaurantRepository.save: " + e.getMessage());
        }
        return false;
    }

    @Override
    public synchronized boolean delete(int id) {
        String sql = "DELETE FROM restaurants WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcRestaurantRepository.delete: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Restaurant> search(String query) {
        List<Restaurant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants WHERE name LIKE ? OR address LIKE ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractRestaurantFromResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcRestaurantRepository.search: " + e.getMessage());
        }
        return list;
    }
}
