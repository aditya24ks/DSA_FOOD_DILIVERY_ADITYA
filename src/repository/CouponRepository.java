package repository;

import model.Coupon;
import java.util.List;

/**
 * Repository interface for managing discount coupons.
 */
public interface CouponRepository {
    Coupon findByCode(String code);
    List<Coupon> findAll();
    boolean save(Coupon coupon);
}
