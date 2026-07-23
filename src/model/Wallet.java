package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Customer's Wallet in the system.
 */
public class Wallet {
    private int id;
    private int customerId;
    private double balance;
    private List<Transaction> transactions = new ArrayList<>();

    public Wallet() {
        this.balance = 0.0;
    }

    public Wallet(Customer customer) {
        this.customerId = customer.getId();
        this.balance = 0.0;
    }

    public Wallet(int id, int customerId, double balance) {
        this.id = id;
        this.customerId = customerId;
        this.balance = balance;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }

    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            this.transactions.add(transaction);
        }
    }

    public void credit(double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Amount to credit must be positive");
        this.balance += amount;
        this.transactions.add(new Transaction(0, this.id, amount, "CREDIT", description));
    }

    public void debit(double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Amount to debit must be positive");
        if (this.balance < amount) throw new IllegalStateException("Insufficient wallet balance");
        this.balance -= amount;
        this.transactions.add(new Transaction(0, this.id, amount, "DEBIT", description));
    }

    @Override
    public String toString() {
        return "Wallet{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", balance=" + balance +
                '}';
    }
}