package service;

import enums.PaymentMethod;
import interfaces.PaymentStrategy;

/**
 * Strategy pattern executor for UPI Payments (e.g. Google Pay, PhonePe).
 */
public class UpiPaymentStrategy implements PaymentStrategy {
    private final String upiId;

    public UpiPaymentStrategy(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public boolean pay(double amount) {
        if (upiId == null || !upiId.contains("@")) {
            System.err.println("Invalid UPI ID. Transaction rejected.");
            return false;
        }
        System.out.println("Processing UPI payment of Rs. " + amount + " to VPA: " + upiId);
        return true; // Mock success
    }

    @Override
    public PaymentMethod getMethodType() {
        return PaymentMethod.UPI;
    }
}
