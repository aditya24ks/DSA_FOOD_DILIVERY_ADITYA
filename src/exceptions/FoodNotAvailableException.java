package exceptions;

/**
 * Thrown when trying to order a dish that is out of stock/unavailable.
 */
public class FoodNotAvailableException extends Exception {
    public FoodNotAvailableException(String message) {
        super(message);
    }
}
