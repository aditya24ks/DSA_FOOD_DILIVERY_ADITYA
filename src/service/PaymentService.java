package service;

import enums.PaymentMethod;
import enums.PaymentStatus;
import interfaces.PaymentStrategy;
import model.Payment;
import repository.PaymentRepository;
import repository.RepositoryFactory;
import exceptions.PaymentFailedException;

/**
 * Service managing checkout payments processing using strategy executors.
 */
public class PaymentService {
    private final PaymentRepository paymentRepo;

    public PaymentService() {
        this.paymentRepo = RepositoryFactory.getPaymentRepository();
    }

    /**
     * Processes payment for an order using a selected checkout strategy.
     */
    public Payment processPayment(int orderId, int customerId, double amount, PaymentMethod method, PaymentStrategy strategy) throws PaymentFailedException {
        if (strategy == null) {
            throw new PaymentFailedException("No payment strategy selected.");
        }

        // Execute payment strategy
        boolean success = false;
        try {
            success = strategy.pay(amount);
        } catch (Exception e) {
            System.err.println("Exception inside payment strategy execution: " + e.getMessage());
            success = false;
        }

        Payment payment = new Payment(0, orderId, customerId, amount, method, success ? PaymentStatus.COMPLETED : PaymentStatus.FAILED);
        boolean saved = paymentRepo.save(payment);
        
        if (!success) {
            throw new PaymentFailedException("Payment failed using method: " + method);
        }

        return payment;
    }

    public Payment getPaymentByOrder(int orderId) {
        return paymentRepo.findByOrderId(orderId);
    }
}
