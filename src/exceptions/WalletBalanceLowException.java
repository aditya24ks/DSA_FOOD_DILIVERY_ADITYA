package exceptions;

/**
 * Thrown when trying to check out with Wallet strategy but balance is low.
 */
public class WalletBalanceLowException extends Exception {
    public WalletBalanceLowException(String message) {
        super(message);
    }
}
