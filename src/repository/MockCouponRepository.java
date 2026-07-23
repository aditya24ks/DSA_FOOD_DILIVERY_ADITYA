package repository;

import model.Coupon;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock implementation of CouponRepository.
 */
public class MockCouponRepository implements CouponRepository {
    private static final Map<String, Coupon> coupons = new HashMap<>();
    private static int nextId = 4;

    static {
        LocalDate farFuture = LocalDate.now().plusYears(5);
        coupons.put("ZOMATO50", new Coupon(1, "ZOMATO50", 50.00, 0.00, 300.00, 150.00, farFuture));
        coupons.put("FLAT100", new Coupon(2, "FLAT100", 0.00, 100.00, 400.00, 100.00, farFuture));
        coupons.put("FREE50", new Coupon(3, "FREE50", 10.00, 0.00, 100.00, 50.00, farFuture));
    }

    @Override
    public Coupon findByCode(String code) {
        if (code == null) return null;
        return coupons.get(code.toUpperCase().trim());
    }

    @Override
    public List<Coupon> findAll() {
        return new ArrayList<>(coupons.values());
    }

    @Override
    public synchronized boolean save(Coupon coupon) {
        if (coupon == null) return false;
        if (coupon.getId() == 0) {
            coupon.setId(nextId++);
        }
        coupons.put(coupon.getCode().toUpperCase().trim(), coupon);
        return true;
    }
}
