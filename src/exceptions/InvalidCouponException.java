package exceptions;

/**
 * Thrown when trying to apply an invalid or expired coupon code.
 */
public class InvalidCouponException extends Exception {
    public InvalidCouponException(String message) {
        super(message);
    }
}
