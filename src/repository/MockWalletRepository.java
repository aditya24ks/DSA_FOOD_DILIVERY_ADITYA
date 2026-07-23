package repository;

import model.Wallet;
import model.Transaction;
import java.util.HashMap;
import java.util.Map;

/**
 * Mock implementation of WalletRepository.
 */
public class MockWalletRepository implements WalletRepository {
    private static final Map<Integer, Wallet> wallets = new HashMap<>();
    private static int nextWalletId = 3;
    private static int nextTxId = 1;

    static {
        // Pre-populate wallets matching customers
        wallets.put(6, new Wallet(1, 6, 1500.00));
        wallets.put(7, new Wallet(2, 7, 50.00));
    }

    @Override
    public Wallet findByCustomerId(int customerId) {
        if (!wallets.containsKey(customerId)) {
            // Lazy initialize a wallet if it does not exist
            wallets.put(customerId, new Wallet(nextWalletId++, customerId, 0.0));
        }
        return wallets.get(customerId);
    }

    @Override
    public synchronized boolean save(Wallet wallet) {
        if (wallet == null) return false;
        wallets.put(wallet.getCustomerId(), wallet);
        return true;
    }

    @Override
    public synchronized boolean addTransaction(Transaction transaction) {
        if (transaction == null) return false;
        if (transaction.getId() == 0) {
            transaction.setId(nextTxId++);
        }
        
        // Find wallet by walletId
        for (Wallet w : wallets.values()) {
            if (w.getId() == transaction.getWalletId()) {
                w.addTransaction(transaction);
                return true;
            }
        }
        return false;
    }
}
