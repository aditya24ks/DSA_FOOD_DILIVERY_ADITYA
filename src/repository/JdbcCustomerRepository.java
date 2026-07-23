package repository;

import database.DatabaseConnection;
import model.*;
import enums.UserRole;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of CustomerRepository for MySQL database integration.
 */
public class JdbcCustomerRepository implements CustomerRepository {

    private Person extractPersonFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String password = rs.getString("password");
        UserRole role = UserRole.valueOf(rs.getString("role"));

        switch (role) {
            case ADMIN:
                return new Admin(id, name, email, phone, password);
            case CUSTOMER:
                Customer customer = new Customer(id, name, email, phone, password);
                customer.getWallet().setBalance(rs.getDouble("wallet_balance"));
                return customer;
            case RESTAURANT_OWNER:
                return new RestaurantOwner(id, name, email, phone, password);
            case DELIVERY_PARTNER:
                DeliveryPartner dp = new DeliveryPartner(id, name, email, phone, password, rs.getString("vehicle_number"));
                dp.setRating(rs.getDouble("rating"));
                dp.setOnline(rs.getBoolean("is_online"));
                dp.setLatitude(rs.getDouble("latitude"));
                dp.setLongitude(rs.getDouble("longitude"));
                return dp;
            default:
                return null;
        }
    }

    @Override
    public Person findById(int id) {
        String sql = "SELECT u.*, c.wallet_balance, dp.rating, dp.is_online, dp.vehicle_number, dp.latitude, dp.longitude " +
                     "FROM users u " +
                     "LEFT JOIN customers c ON u.id = c.id " +
                     "LEFT JOIN delivery_partners dp ON u.id = dp.id " +
                     "WHERE u.id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractPersonFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcCustomerRepository.findById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Person findByEmail(String email) {
        String sql = "SELECT u.*, c.wallet_balance, dp.rating, dp.is_online, dp.vehicle_number, dp.latitude, dp.longitude " +
                     "FROM users u " +
                     "LEFT JOIN customers c ON u.id = c.id " +
                     "LEFT JOIN delivery_partners dp ON u.id = dp.id " +
                     "WHERE u.email = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractPersonFromResultSet(rs);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcCustomerRepository.findByEmail: " + e.getMessage());
        }
        return null;
    }

    @Override
    public synchronized boolean save(Person person) {
        if (person == null) return false;
        String sqlUser = "INSERT INTO users (name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psUser = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, person.getName());
                psUser.setString(2, person.getEmail());
                psUser.setString(3, person.getPhone());
                psUser.setString(4, person.getPassword());
                psUser.setString(5, person.getRole().name());
                
                int affected = psUser.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet gk = psUser.getGeneratedKeys()) {
                    if (gk.next()) {
                        person.setId(gk.getInt(1));
                    }
                }
            }

            // Save role specific tables
            if (person instanceof Customer) {
                String sqlCust = "INSERT INTO customers (id, wallet_balance) VALUES (?, ?)";
                try (PreparedStatement psCust = conn.prepareStatement(sqlCust)) {
                    psCust.setInt(1, person.getId());
                    psCust.setDouble(2, ((Customer) person).getWallet().getBalance());
                    psCust.executeUpdate();
                }
            } else if (person instanceof RestaurantOwner) {
                String sqlOwner = "INSERT INTO restaurant_owners (id) VALUES (?)";
                try (PreparedStatement psOwner = conn.prepareStatement(sqlOwner)) {
                    psOwner.setInt(1, person.getId());
                    psOwner.executeUpdate();
                }
            } else if (person instanceof DeliveryPartner) {
                String sqlPartner = "INSERT INTO delivery_partners (id, rating, is_online, vehicle_number, latitude, longitude) VALUES (?, ?, ?, ?, ?, ?)";
                DeliveryPartner dp = (DeliveryPartner) person;
                try (PreparedStatement psPartner = conn.prepareStatement(sqlPartner)) {
                    psPartner.setInt(1, dp.getId());
                    psPartner.setDouble(2, dp.getRating());
                    psPartner.setBoolean(3, dp.isOnline());
                    psPartner.setString(4, dp.getVehicleNumber());
                    psPartner.setDouble(5, dp.getLatitude());
                    psPartner.setDouble(6, dp.getLongitude());
                    psPartner.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            System.err.println("Error in JdbcCustomerRepository.save: " + e.getMessage());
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
    public synchronized boolean update(Person person) {
        if (person == null) return false;
        String sqlUser = "UPDATE users SET name = ?, phone = ?, password = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psUser = conn.prepareStatement(sqlUser)) {
                psUser.setString(1, person.getName());
                psUser.setString(2, person.getPhone());
                psUser.setString(3, person.getPassword());
                psUser.setInt(4, person.getId());
                psUser.executeUpdate();
            }

            // Update role specific tables
            if (person instanceof Customer) {
                String sqlCust = "UPDATE customers SET wallet_balance = ? WHERE id = ?";
                try (PreparedStatement psCust = conn.prepareStatement(sqlCust)) {
                    psCust.setDouble(1, ((Customer) person).getWallet().getBalance());
                    psCust.setInt(2, person.getId());
                    psCust.executeUpdate();
                }
            } else if (person instanceof DeliveryPartner) {
                String sqlPartner = "UPDATE delivery_partners SET rating = ?, is_online = ?, vehicle_number = ?, latitude = ?, longitude = ? WHERE id = ?";
                DeliveryPartner dp = (DeliveryPartner) person;
                try (PreparedStatement psPartner = conn.prepareStatement(sqlPartner)) {
                    psPartner.setDouble(1, dp.getRating());
                    psPartner.setBoolean(2, dp.isOnline());
                    psPartner.setString(3, dp.getVehicleNumber());
                    psPartner.setDouble(4, dp.getLatitude());
                    psPartner.setDouble(5, dp.getLongitude());
                    psPartner.setInt(6, dp.getId());
                    psPartner.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            System.err.println("Error in JdbcCustomerRepository.update: " + e.getMessage());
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
    public synchronized boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcCustomerRepository.delete: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Person> findAll() {
        List<Person> list = new ArrayList<>();
        String sql = "SELECT u.*, c.wallet_balance, dp.rating, dp.is_online, dp.vehicle_number, dp.latitude, dp.longitude " +
                     "FROM users u " +
                     "LEFT JOIN customers c ON u.id = c.id " +
                     "LEFT JOIN delivery_partners dp ON u.id = dp.id";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Person person = extractPersonFromResultSet(rs);
                if (person != null) {
                    list.add(person);
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcCustomerRepository.findAll: " + e.getMessage());
        }
        return list;
    }
}
