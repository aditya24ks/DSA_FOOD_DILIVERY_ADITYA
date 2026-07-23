package service;

import model.Coupon;
import interfaces.DiscountStrategy;
import repository.CouponRepository;
import repository.RepositoryFactory;
import exceptions.InvalidCouponException;
import java.util.List;

/**
 * Service managing coupons validations and calculations (Discount Strategy).
 */
public class CouponService implements DiscountStrategy {
    private final CouponRepository couponRepo;

    public CouponService() {
        this.couponRepo = RepositoryFactory.getCouponRepository();
    }

    public List<Coupon> getAllCoupons() {
        return couponRepo.findAll();
    }

    public Coupon getCouponByCode(String code) {
        return couponRepo.findByCode(code);
    }

    /**
     * Validates if a coupon is active and can be applied to the order subtotal.
     */
    public boolean validateCoupon(String code, double orderTotal) throws InvalidCouponException {
        Coupon c = couponRepo.findByCode(code);
        if (c == null) {
            throw new InvalidCouponException("Coupon code does not exist.");
        }
        if (!c.isActive()) {
            throw new InvalidCouponException("Coupon is expired or inactive.");
        }
        if (orderTotal < c.getMinBillAmount()) {
            throw new InvalidCouponException("Minimum subtotal of Rs. " + c.getMinBillAmount() + " required for this coupon.");
        }
        return true;
    }

    @Override
    public double calculateDiscount(double orderTotal, Coupon coupon) {
        if (coupon == null || !coupon.isActive() || orderTotal < coupon.getMinBillAmount()) {
            return 0.0;
        }

        double discount = 0.0;
        if (coupon.getDiscountPercentage() > 0) {
            discount = orderTotal * (coupon.getDiscountPercentage() / 100.0);
            if (coupon.getMaxDiscountAmount() > 0 && discount > coupon.getMaxDiscountAmount()) {
                discount = coupon.getMaxDiscountAmount();
            }
        } else if (coupon.getFlatDiscountAmount() > 0) {
            discount = coupon.getFlatDiscountAmount();
        }
        return discount;
    }
}
