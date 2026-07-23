package repository;

import database.DatabaseConnection;
import model.Payment;
import enums.PaymentMethod;
import enums.PaymentStatus;
import java.sql.*;

/**
 * JDBC implementation of PaymentRepository.
 */
public class JdbcPaymentRepository implements PaymentRepository {

    private Payment extractPaymentFromResultSet(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setOrderId(rs.getInt("order_id"));
        p.setCustomerId(rs.getInt("customer_id"));
        p.setAmount(rs.getDouble("amount"));
        p.setMethod(PaymentMethod.valueOf(rs.getString("method")));
        p.setStatus(PaymentStatus.valueOf(rs.getString("status")));
        p.setTransactionTime(rs.getTimestamp("transaction_time").toLocalDateTime());
        return p;
    }

    @Override
    public Payment findById(int id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractPaymentFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcPaymentRepository.findById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Payment findByOrderId(int orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractPaymentFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcPaymentRepository.findByOrderId: " + e.getMessage());
        }
        return null;
    }

    @Override
    public synchronized boolean save(Payment payment) {
        if (payment == null) return false;
        String sqlInsert = "INSERT INTO payments (order_id, customer_id, amount, method, status, transaction_time) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE payments SET status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            if (payment.getId() == 0) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, payment.getOrderId());
                    ps.setInt(2, payment.getCustomerId());
                    ps.setDouble(3, payment.getAmount());
                    ps.setString(4, payment.getMethod().name());
                    ps.setString(5, payment.getStatus().name());
                    ps.setTimestamp(6, Timestamp.valueOf(payment.getTransactionTime()));
                    
                    int affected = ps.executeUpdate();
                    if (affected > 0) {
                        try (ResultSet gk = ps.getGeneratedKeys()) {
                            if (gk.next()) {
                                payment.setId(gk.getInt(1));
                            }
                        }
                        return true;
                    }
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, payment.getStatus().name());
                    ps.setInt(2, payment.getId());
                    return ps.executeUpdate() > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcPaymentRepository.save: " + e.getMessage());
        }
        return false;
    }
}
