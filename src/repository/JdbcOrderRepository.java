package repository;

import database.DatabaseConnection;
import model.Order;
import model.OrderItem;
import enums.OrderStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of OrderRepository.
 */
public class JdbcOrderRepository implements OrderRepository {

    private Order extractOrderFromResultSet(ResultSet rs, Connection conn) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setRestaurantId(rs.getInt("restaurant_id"));
        o.setSubtotal(rs.getDouble("subtotal"));
        o.setTax(rs.getDouble("tax"));
        o.setDeliveryFee(rs.getDouble("delivery_fee"));
        o.setDiscount(rs.getDouble("discount"));
        o.setGrandTotal(rs.getDouble("grand_total"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        o.setAddressSnapshot(rs.getString("address_snapshot"));
        o.setCouponCode(rs.getString("coupon_code"));
        o.setOrderTime(rs.getTimestamp("order_time").toLocalDateTime());

        // Fetch customer name
        String sqlCust = "SELECT name FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCust)) {
            ps.setInt(1, o.getCustomerId());
            try (ResultSet rsCust = ps.executeQuery()) {
                if (rsCust.next()) {
                    o.setCustomerName(rsCust.getString("name"));
                }
            }
        }

        // Fetch restaurant name
        String sqlRest = "SELECT name FROM restaurants WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlRest)) {
            ps.setInt(1, o.getRestaurantId());
            try (ResultSet rsRest = ps.executeQuery()) {
                if (rsRest.next()) {
                    o.setRestaurantName(rsRest.getString("name"));
                }
            }
        }

        // Fetch order items
        String sqlItems = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlItems)) {
            ps.setInt(1, o.getId());
            try (ResultSet rsItems = ps.executeQuery()) {
                while (rsItems.next()) {
                    OrderItem item = new OrderItem(
                        rsItems.getInt("id"),
                        rsItems.getInt("order_id"),
                        rsItems.getInt("menu_item_id"),
                        rsItems.getString("item_name"),
                        rsItems.getDouble("price_snapshot"),
                        rsItems.getInt("quantity")
                    );
                    o.addOrderItem(item);
                }
            }
        }

        return o;
    }

    @Override
    public Order findById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractOrderFromResultSet(rs, conn);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcOrderRepository.findById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Order> findByCustomerId(int customerId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY order_time DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractOrderFromResultSet(rs, conn));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcOrderRepository.findByCustomerId: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Order> findByRestaurantId(int restaurantId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE restaurant_id = ? ORDER BY order_time DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractOrderFromResultSet(rs, conn));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcOrderRepository.findByRestaurantId: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean save(Order order) {
        if (order == null) return false;
        String sqlInsert = "INSERT INTO orders (customer_id, restaurant_id, subtotal, tax, delivery_fee, discount, grand_total, status, address_snapshot, coupon_code, order_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, order.getCustomerId());
                ps.setInt(2, order.getRestaurantId());
                ps.setDouble(3, order.getSubtotal());
                ps.setDouble(4, order.getTax());
                ps.setDouble(5, order.getDeliveryFee());
                ps.setDouble(6, order.getDiscount());
                ps.setDouble(7, order.getGrandTotal());
                ps.setString(8, order.getStatus().name());
                ps.setString(9, order.getAddressSnapshot());
                ps.setString(10, order.getCouponCode());
                ps.setTimestamp(11, Timestamp.valueOf(order.getOrderTime()));
                
                int affected = ps.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        order.setId(gk.getInt(1));
                    }
                }
            }

            // Save order items snapshot
            String sqlItem = "INSERT INTO order_items (order_id, menu_item_id, item_name, price_snapshot, quantity) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                for (OrderItem item : order.getItems()) {
                    psItem.setInt(1, order.getId());
                    psItem.setInt(2, item.getMenuItemId());
                    psItem.setString(3, item.getItemName());
                    psItem.setDouble(4, item.getPriceSnapshot());
                    psItem.setInt(5, item.getQuantity());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            System.err.println("Error in JdbcOrderRepository.save: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* Ignore */ }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { /* Ignore */ }
            }
        }
    }

    @Override
    public synchronized boolean updateStatus(int orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcOrderRepository.updateStatus: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Order> findAll() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_time DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractOrderFromResultSet(rs, conn));
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcOrderRepository.findAll: " + e.getMessage());
        }
        return list;
    }
}
