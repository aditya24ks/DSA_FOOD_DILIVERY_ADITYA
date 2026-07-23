package repository;

import model.Wallet;
import model.Transaction;

/**
 * Repository interface for managing customer digital wallet balances and ledgers.
 */
public interface WalletRepository {
    Wallet findByCustomerId(int customerId);
    boolean save(Wallet wallet);
    boolean addTransaction(Transaction transaction);
}
