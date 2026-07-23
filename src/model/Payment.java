package model;

import enums.PaymentMethod;
import enums.PaymentStatus;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a Payment transaction in the system.
 */
public class Payment {
    private int id;
    private int orderId;
    private int customerId;
    private double amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private LocalDateTime transactionTime;

    public Payment() {
        this.status = PaymentStatus.PENDING;
        this.transactionTime = LocalDateTime.now();
    }

    public Payment(int id, int orderId, int customerId, double amount, PaymentMethod method, PaymentStatus status) {
        this.id = id;
        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.transactionTime = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public LocalDateTime getTransactionTime() { return transactionTime; }
    public void setTransactionTime(LocalDateTime transactionTime) { this.transactionTime = transactionTime; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return id == payment.id && orderId == payment.orderId && customerId == payment.customerId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orderId, customerId);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", method=" + method +
                ", status=" + status +
                '}';
    }
}