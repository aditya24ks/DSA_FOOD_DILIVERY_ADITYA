package interfaces;

import model.Coupon;

/**
 * Strategy interface for calculating discounts using coupons.
 */
public interface DiscountStrategy {
    /**
     * Calculates discount based on order amount and coupon details.
     * @param orderTotal The subtotal of order.
     * @param coupon The coupon applied.
     * @return Calculated discount amount.
     */
    double calculateDiscount(double orderTotal, Coupon coupon);
}
