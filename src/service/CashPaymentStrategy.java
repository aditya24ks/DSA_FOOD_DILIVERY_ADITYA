package service;

import enums.PaymentMethod;
import interfaces.PaymentStrategy;

/**
 * Strategy pattern executor for Cash on Delivery (COD).
 */
public class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing Cash on Delivery for amount Rs. " + amount);
        return true; // COD is always successful at checkout, collected at delivery
    }

    @Override
    public PaymentMethod getMethodType() {
        return PaymentMethod.CASH;
    }
}
