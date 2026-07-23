package enums;

/**
 * Represents the various states of an Order in the system.
 */
public enum OrderStatus {
    PLACED,
    ACCEPTED,
    PREPARING,
    PACKED,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}