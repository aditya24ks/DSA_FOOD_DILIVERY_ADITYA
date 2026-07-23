package exceptions;

/**
 * Thrown when trying to order from a closed restaurant.
 */
public class RestaurantClosedException extends Exception {
    public RestaurantClosedException(String message) {
        super(message);
    }
}
