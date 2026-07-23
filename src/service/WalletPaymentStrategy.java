package service;

import enums.PaymentMethod;
import interfaces.PaymentStrategy;
import exceptions.WalletBalanceLowException;

/**
 * Strategy pattern executor for digital Wallet checkouts.
 */
public class WalletPaymentStrategy implements PaymentStrategy {
    private final int customerId;
    private final WalletService walletService;

    public WalletPaymentStrategy(int customerId, WalletService walletService) {
        this.customerId = customerId;
        this.walletService = walletService;
    }

    @Override
    public boolean pay(double amount) {
        try {
            return walletService.debitBalance(customerId, amount, "Order Payment");
        } catch (WalletBalanceLowException e) {
            System.err.println("Wallet transaction rejected: " + e.getMessage());
            return false;
        }
    }

    @Override
    public PaymentMethod getMethodType() {
        return PaymentMethod.WALLET;
    }
}
