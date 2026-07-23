package exceptions;

/**
 * Thrown when a checkout payment fails.
 */
public class PaymentFailedException extends Exception {
    public PaymentFailedException(String message) {
        super(message);
    }
}
