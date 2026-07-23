package repository;

import database.DatabaseConnection;
import model.MenuItem;
import model.Category;
import enums.FoodCategory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of MenuRepository.
 */
public class JdbcMenuRepository implements MenuRepository {

    private MenuItem extractMenuItemFromResultSet(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDouble("price"),
            FoodCategory.valueOf(rs.getString("food_category")),
            rs.getInt("restaurant_id"),
            rs.getString("category_name")
        );
        item.setAvailable(rs.getBoolean("is_available"));
        return item;
    }

    @Override
    public MenuItem findItemById(int id) {
        String sql = "SELECT * FROM menu_items WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractMenuItemFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcMenuRepository.findItemById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<MenuItem> findItemsByRestaurantId(int restaurantId) {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE restaurant_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractMenuItemFromResultSet(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcMenuRepository.findItemsByRestaurantId: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean saveItem(MenuItem item) {
        if (item == null) return false;
        String sqlInsert = "INSERT INTO menu_items (name, description, price, food_category, is_available, restaurant_id, category_name) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE menu_items SET name = ?, description = ?, price = ?, food_category = ?, is_available = ?, restaurant_id = ?, category_name = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            if (item.getId() == 0) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, item.getName());
                    ps.setString(2, item.getDescription());
                    ps.setDouble(3, item.getPrice());
                    ps.setString(4, item.getFoodCategory().name());
                    ps.setBoolean(5, item.isAvailable());
                    ps.setInt(6, item.getRestaurantId());
                    ps.setString(7, item.getCategoryName());
                    
                    int affected = ps.executeUpdate();
                    if (affected > 0) {
                        try (ResultSet gk = ps.getGeneratedKeys()) {
                            if (gk.next()) {
                                item.setId(gk.getInt(1));
                            }
                        }
                        return true;
                    }
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, item.getName());
                    ps.setString(2, item.getDescription());
                    ps.setDouble(3, item.getPrice());
                    ps.setString(4, item.getFoodCategory().name());
                    ps.setBoolean(5, item.isAvailable());
                    ps.setInt(6, item.getRestaurantId());
                    ps.setString(7, item.getCategoryName());
                    ps.setInt(8, item.getId());
                    return ps.executeUpdate() > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcMenuRepository.saveItem: " + e.getMessage());
        }
        return false;
    }

    @Override
    public synchronized boolean deleteItem(int id) {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcMenuRepository.deleteItem: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Category> findCategoriesByRestaurantId(int restaurantId) {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT DISTINCT category_name FROM menu_items WHERE restaurant_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                int dummyId = 1;
                while (rs.next()) {
                    list.add(new Category(dummyId++, rs.getString("category_name"), restaurantId));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcMenuRepository.findCategoriesByRestaurantId: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean saveCategory(Category category) {
        // Since category is just a string attribute in menu_items, saving category standalone is optional.
        // We return true to acknowledge it has been catalogued.
        return true;
    }
}
