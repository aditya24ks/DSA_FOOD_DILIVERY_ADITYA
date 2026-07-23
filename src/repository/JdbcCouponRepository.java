package repository;

import database.DatabaseConnection;
import model.Coupon;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of CouponRepository.
 */
public class JdbcCouponRepository implements CouponRepository {

    private Coupon extractCouponFromResultSet(ResultSet rs) throws SQLException {
        Coupon c = new Coupon(
            rs.getInt("id"),
            rs.getString("code"),
            rs.getDouble("discount_percentage"),
            rs.getDouble("flat_discount_amount"),
            rs.getDouble("min_bill_amount"),
            rs.getDouble("max_discount_amount"),
            rs.getDate("expiry_date").toLocalDate()
        );
        c.setActive(rs.getBoolean("is_active"));
        return c;
    }

    @Override
    public Coupon findByCode(String code) {
        if (code == null) return null;
        String sql = "SELECT * FROM coupons WHERE code = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.toUpperCase().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractCouponFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcCouponRepository.findByCode: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Coupon> findAll() {
        List<Coupon> list = new ArrayList<>();
        String sql = "SELECT * FROM coupons";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractCouponFromResultSet(rs));
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcCouponRepository.findAll: " + e.getMessage());
        }
        return list;
    }

    @Override
    public synchronized boolean save(Coupon coupon) {
        if (coupon == null) return false;
        String sql = "INSERT INTO coupons (code, discount_percentage, flat_discount_amount, min_bill_amount, max_discount_amount, expiry_date, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, coupon.getCode().toUpperCase().trim());
            ps.setDouble(2, coupon.getDiscountPercentage());
            ps.setDouble(3, coupon.getFlatDiscountAmount());
            ps.setDouble(4, coupon.getMinBillAmount());
            ps.setDouble(5, coupon.getMaxDiscountAmount());
            ps.setDate(6, Date.valueOf(coupon.getExpiryDate()));
            ps.setBoolean(7, coupon.isActive());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        coupon.setId(gk.getInt(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcCouponRepository.save: " + e.getMessage());
        }
        return false;
    }
}
