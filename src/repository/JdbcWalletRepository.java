package repository;

import database.DatabaseConnection;
import model.Wallet;
import model.Transaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of WalletRepository.
 */
public class JdbcWalletRepository implements WalletRepository {

    @Override
    public Wallet findByCustomerId(int customerId) {
        String sqlWallet = "SELECT * FROM customers WHERE id = ?";
        Wallet w = null;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlWallet)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // In database table, we use customerId directly as primary key and map it to walletId for simpler schema
                    w = new Wallet(rs.getInt("id"), customerId, rs.getDouble("wallet_balance"));
                }
            }

            // If customer has a record but no wallet load, initialize
            if (w == null) {
                return new Wallet(customerId, customerId, 0.0);
            }

            // Load transactions for this wallet
            String sqlTx = "SELECT * FROM transactions WHERE wallet_id = ? ORDER BY timestamp DESC";
            try (PreparedStatement psTx = conn.prepareStatement(sqlTx)) {
                psTx.setInt(1, w.getId());
                try (ResultSet rsTx = psTx.executeQuery()) {
                    while (rsTx.next()) {
                        Transaction tx = new Transaction(
                            rsTx.getInt("id"),
                            rsTx.getInt("wallet_id"),
                            rsTx.getDouble("amount"),
                            rsTx.getString("type"),
                            rsTx.getString("description")
                        );
                        tx.setTimestamp(rsTx.getTimestamp("timestamp").toLocalDateTime());
                        w.addTransaction(tx);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcWalletRepository.findByCustomerId: " + e.getMessage());
        }
        return w;
    }

    @Override
    public synchronized boolean save(Wallet wallet) {
        if (wallet == null) return false;
        String sql = "UPDATE customers SET wallet_balance = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, wallet.getBalance());
            ps.setInt(2, wallet.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Error in JdbcWalletRepository.save: " + e.getMessage());
            return false;
        }
    }

    @Override
    public synchronized boolean addTransaction(Transaction tx) {
        if (tx == null) return false;
        String sql = "INSERT INTO transactions (wallet_id, amount, type, description, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, tx.getWalletId());
            ps.setDouble(2, tx.getAmount());
            ps.setString(3, tx.getType());
            ps.setString(4, tx.getDescription());
            ps.setTimestamp(5, Timestamp.valueOf(tx.getTimestamp()));
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        tx.setId(gk.getInt(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error in JdbcWalletRepository.addTransaction: " + e.getMessage());
        }
        return false;
    }
}
