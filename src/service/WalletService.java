package service;

import model.Wallet;
import model.Transaction;
import model.Person;
import enums.NotificationType;
import repository.WalletRepository;
import repository.CustomerRepository;
import repository.RepositoryFactory;
import exceptions.WalletBalanceLowException;

/**
 * Service managing user wallet transactions, balances, and ledger auditing.
 */
public class WalletService {
    private final WalletRepository walletRepo;

    public WalletService() {
        this.walletRepo = RepositoryFactory.getWalletRepository();
    }

    /**
     * Retrieves a customer's wallet balance and transactions.
     */
    public Wallet getWalletByCustomer(int customerId) {
        return walletRepo.findByCustomerId(customerId);
    }

    /**
     * Credits/Top-ups the customer's wallet balance.
     */
    public synchronized boolean creditBalance(int customerId, double amount, String description) {
        Wallet w = getWalletByCustomer(customerId);
        if (w != null) {
            w.credit(amount, description);
            boolean saved = walletRepo.save(w);
            if (saved) {
                Transaction latest = w.getTransactions().get(w.getTransactions().size() - 1);
                latest.setWalletId(w.getId());
                walletRepo.addTransaction(latest);
                
                // Dispatch notification for UI topbar synch
                Person recipient = RepositoryFactory.getCustomerRepository().findById(customerId);
                if (recipient != null) {
                    new NotificationService().sendNotification(recipient, "Wallet Credited", "Credited Rs. " + amount, NotificationType.TRANSACTION);
                }
            }
            return saved;
        }
        return false;
    }

    /**
     * Debits the customer's wallet balance.
     */
    public synchronized boolean debitBalance(int customerId, double amount, String description) throws WalletBalanceLowException {
        Wallet w = getWalletByCustomer(customerId);
        if (w == null) {
            throw new WalletBalanceLowException("Wallet record not found.");
        }
        if (w.getBalance() < amount) {
            throw new WalletBalanceLowException("Insufficient wallet balance. Available: Rs. " + w.getBalance() + ", Required: Rs. " + amount);
        }
        
        w.debit(amount, description);
        boolean saved = walletRepo.save(w);
        if (saved) {
            Transaction latest = w.getTransactions().get(w.getTransactions().size() - 1);
            latest.setWalletId(w.getId());
            walletRepo.addTransaction(latest);
            
            // Dispatch notification for UI topbar synch
            Person recipient = RepositoryFactory.getCustomerRepository().findById(customerId);
            if (recipient != null) {
                new NotificationService().sendNotification(recipient, "Wallet Debited", "Debited Rs. " + amount, NotificationType.TRANSACTION);
            }
        }
        return saved;
    }
}
