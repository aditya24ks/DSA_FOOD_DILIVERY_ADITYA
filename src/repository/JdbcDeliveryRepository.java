package repository;

import database.DatabaseConnection;
import model.Delivery;
import model.DeliveryPartner;
import enums.DeliveryStatus;
import enums.UserRole;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of DeliveryRepository.
 */
public class JdbcDeliveryRepository implements DeliveryRepository {

    private Delivery extractDeliveryFromResultSet(ResultSet rs, Connection conn) throws SQLException {
        Delivery d = new Delivery();
        d.setId(rs.getInt("id"));
        d.setOrderId(rs.getInt("order_id"));
        d.setDeliveryPartnerId(rs.getInt("delivery_partner_id"));
        d.setStatus(DeliveryStatus.valueOf(rs.getString("status")));
        d.setCurrentLatitude(rs.getDouble("current_latitude"));
        d.setCurrentLongitude(rs.getDouble("current_longitude"));
        d.setAssignedTime(rs.getTimestamp("assigned_time").toLocalDateTime());
        Timestamp dt = rs.getTimestamp("delivered_time");
        d.setDeliveredTime(dt != null ? dt.toLocalDateTime() : null);

        // Fetch partner details
        String sqlPartner = "SELECT name, phone FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlPartner)) {
            ps.setInt(1, d.getDeliveryPartnerId());
            try (ResultSet rsP = ps.executeQuery()) {
                if (rsP.next()) {
                    d.setDeliveryPartnerName(rsP.getString("name"));
                    d.setDeliveryPartnerPhone(rsP.getString("phone"));
                }
            }
        }
        return d;
    }

    private DeliveryPartner extractPartnerFromResultSet(ResultSet rs) throws SQLException {
        DeliveryPartner dp = new DeliveryPartner(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("password"),
            rs.getString("vehicle_number")
        );
        dp.setRating(rs.getDouble("rating"));
        dp.setOnline(rs.getBoolean("is_online"));
        dp.setLatitude(rs.getDouble("latitude"));
        dp.setLongitude(rs.getDouble("longitude"));
        return dp;
    }

    @Override
    public Delivery findByOrderId(int orderId) {
        String sql = "SELECT * FROM deliveries WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractDeliveryFromResultSet(rs, conn);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.findByOrderId: " + e.getMessage());
        }
        return null;
    }

    @Override
    public synchronized boolean save(Delivery d) {
        if (d == null) return false;
        String sqlInsert = "INSERT INTO deliveries (order_id, delivery_partner_id, status, current_latitude, current_longitude, assigned_time, delivered_time) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getOrderId());
            ps.setInt(2, d.getDeliveryPartnerId());
            ps.setString(3, d.getStatus().name());
            ps.setDouble(4, d.getCurrentLatitude());
            ps.setDouble(5, d.getCurrentLongitude());
            ps.setTimestamp(6, Timestamp.valueOf(d.getAssignedTime()));
            ps.setTimestamp(7, d.getDeliveredTime() != null ? Timestamp.valueOf(d.getDeliveredTime()) : null);
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        d.setId(gk.getInt(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.save: " + e.getMessage());
        }
        return false;
    }

    @Override
    public synchronized boolean updatePosition(int deliveryId, double latitude, double longitude) {
        String sqlDeliv = "UPDATE deliveries SET current_latitude = ?, current_longitude = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);
            
            int pId = -1;
            try (PreparedStatement ps = conn.prepareStatement(sqlDeliv)) {
                ps.setDouble(1, latitude);
                ps.setDouble(2, longitude);
                ps.setInt(3, deliveryId);
                ps.executeUpdate();
            }

            // Find partner ID from delivery
            String sqlFindP = "SELECT delivery_partner_id FROM deliveries WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlFindP)) {
                ps.setInt(1, deliveryId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        pId = rs.getInt("delivery_partner_id");
                    }
                }
            }

            // Update partner details coordinate
            if (pId != -1) {
                String sqlPartner = "UPDATE delivery_partners SET latitude = ?, longitude = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlPartner)) {
                    ps.setDouble(1, latitude);
                    ps.setDouble(2, longitude);
                    ps.setInt(3, pId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.updatePosition: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
    }

    @Override
    public synchronized boolean updateStatus(int deliveryId, DeliveryStatus status) {
        String sql = "UPDATE deliveries SET status = ?, delivered_time = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (status == DeliveryStatus.DELIVERED) {
                ps.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }
            ps.setInt(3, deliveryId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.updateStatus: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<DeliveryPartner> findAvailablePartners() {
        List<DeliveryPartner> list = new ArrayList<>();
        String sql = "SELECT u.*, dp.* FROM delivery_partners dp JOIN users u ON u.id = dp.id WHERE dp.is_online = TRUE";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractPartnerFromResultSet(rs));
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.findAvailablePartners: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean updatePartnerStatus(int partnerId, boolean isOnline) {
        String sql = "UPDATE delivery_partners SET is_online = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isOnline);
            ps.setInt(2, partnerId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.updatePartnerStatus: " + e.getMessage());
            return false;
        }
    }

    @Override
    public DeliveryPartner findPartnerById(int partnerId) {
        String sql = "SELECT u.*, dp.* FROM delivery_partners dp JOIN users u ON u.id = dp.id WHERE dp.id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partnerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractPartnerFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.findPartnerById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Delivery> findHistoryByPartnerId(int partnerId) {
        List<Delivery> list = new ArrayList<>();
        String sql = "SELECT * FROM deliveries WHERE delivery_partner_id = ? ORDER BY assigned_time DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partnerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractDeliveryFromResultSet(rs, conn));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcDeliveryRepository.findHistoryByPartnerId: " + e.getMessage());
        }
        return list;
    }
}
