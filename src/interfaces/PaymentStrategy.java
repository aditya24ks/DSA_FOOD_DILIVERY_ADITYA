package interfaces;

import enums.PaymentMethod;

/**
 * Strategy interface for executing payments.
 */
public interface PaymentStrategy {
    /**
     * Executes the payment for a specified amount.
     * @param amount The amount to pay.
     * @return true if payment succeeded, false otherwise.
     */
    boolean pay(double amount);

    /**
     * Returns the payment method enum associated with this strategy.
     * @return PaymentMethod
     */
    PaymentMethod getMethodType();
}
