package repository;

import model.Payment;

/**
 * Repository interface for logging checkout transactions.
 */
public interface PaymentRepository {
    Payment findById(int id);
    Payment findByOrderId(int orderId);
    boolean save(Payment payment);
}
