package exceptions;

/**
 * Thrown when user credentials or signup properties are invalid.
 */
public class InvalidUserException extends Exception {
    public InvalidUserException(String message) {
        super(message);
    }
}
