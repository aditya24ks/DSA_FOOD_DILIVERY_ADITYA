package service;

import enums.PaymentMethod;
import interfaces.PaymentStrategy;

/**
 * Strategy pattern executor for Net Banking checkouts.
 */
public class NetBankingPaymentStrategy implements PaymentStrategy {
    private final String bankName;
    private final String credentials;

    public NetBankingPaymentStrategy(String bankName, String credentials) {
        this.bankName = bankName;
        this.credentials = credentials;
    }

    @Override
    public boolean pay(double amount) {
        if (bankName == null || credentials == null || credentials.trim().isEmpty()) {
            System.err.println("Invalid bank details. Transaction rejected.");
            return false;
        }
        System.out.println("Processing Net Banking payment of Rs. " + amount + " through " + bankName);
        return true; // Mock success
    }

    @Override
    public PaymentMethod getMethodType() {
        return PaymentMethod.NET_BANKING;
    }
}
