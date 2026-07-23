package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a Discount Coupon in the system.
 */
public class Coupon {
    private int id;
    private String code;
    private double discountPercentage; // e.g., 20.0 for 20%
    private double flatDiscountAmount; // e.g., 100.0 for Rs 100 off
    private double minBillAmount;
    private double maxDiscountAmount;
    private LocalDate expiryDate;
    private boolean isActive;

    public Coupon() {
        this.isActive = true;
    }

    public Coupon(int id, String code, double discountPercentage, double flatDiscountAmount, double minBillAmount, double maxDiscountAmount, LocalDate expiryDate) {
        this.id = id;
        this.code = code;
        this.discountPercentage = discountPercentage;
        this.flatDiscountAmount = flatDiscountAmount;
        this.minBillAmount = minBillAmount;
        this.maxDiscountAmount = maxDiscountAmount;
        this.expiryDate = expiryDate;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public double getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(double discountPercentage) { this.discountPercentage = discountPercentage; }

    public double getFlatDiscountAmount() { return flatDiscountAmount; }
    public void setFlatDiscountAmount(double flatDiscountAmount) { this.flatDiscountAmount = flatDiscountAmount; }

    public double getMinBillAmount() { return minBillAmount; }
    public void setMinBillAmount(double minBillAmount) { this.minBillAmount = minBillAmount; }

    public double getMaxDiscountAmount() { return maxDiscountAmount; }
    public void setMaxDiscountAmount(double maxDiscountAmount) { this.maxDiscountAmount = maxDiscountAmount; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return isActive && (expiryDate == null || !today.isAfter(expiryDate));
    }

    public void setActive(boolean active) { isActive = active; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coupon coupon = (Coupon) o;
        return id == coupon.id && Objects.equals(code, coupon.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code);
    }

    @Override
    public String toString() {
        return "Coupon{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", active=" + isActive +
                '}';
    }
}
