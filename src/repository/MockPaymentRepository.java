package repository;

import model.Payment;
import java.util.HashMap;
import java.util.Map;

/**
 * Mock implementation of PaymentRepository.
 */
public class MockPaymentRepository implements PaymentRepository {
    private static final Map<Integer, Payment> payments = new HashMap<>();
    private static int nextId = 1;

    @Override
    public Payment findById(int id) {
        return payments.get(id);
    }

    @Override
    public Payment findByOrderId(int orderId) {
        for (Payment p : payments.values()) {
            if (p.getOrderId() == orderId) {
                return p;
            }
        }
        return null;
    }

    @Override
    public synchronized boolean save(Payment payment) {
        if (payment == null) return false;
        if (payment.getId() == 0) {
            payment.setId(nextId++);
        }
        payments.put(payment.getId(), payment);
        return true;
    }
}
