package service;

import enums.PaymentMethod;
import interfaces.PaymentStrategy;

/**
 * Strategy pattern executor for Card Payments.
 */
public class CardPaymentStrategy implements PaymentStrategy {
    private final String cardNumber;
    private final String expiryDate;
    private final String cvv;

    public CardPaymentStrategy(String cardNumber, String expiryDate, String cvv) {
        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
    }

    @Override
    public boolean pay(double amount) {
        if (cardNumber == null || cardNumber.length() < 12 || cvv == null || cvv.length() < 3) {
            System.err.println("Invalid card details provided. Transaction rejected.");
            return false;
        }
        System.out.println("Processing Card payment of Rs. " + amount + " for card ending in " + cardNumber.substring(cardNumber.length() - 4));
        return true; // Mock success
    }

    @Override
    public PaymentMethod getMethodType() {
        return PaymentMethod.CARD;
    }
}
