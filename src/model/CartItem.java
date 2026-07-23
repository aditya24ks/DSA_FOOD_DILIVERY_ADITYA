package model;

import java.util.Objects;

/**
 * Represents an item in a Cart.
 */
public class CartItem {
    private MenuItem item;
    private int quantity;

    public CartItem() {}

    public CartItem(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    // Getters and Setters
    public MenuItem getItem() { return item; }
    public void setItem(MenuItem item) { this.item = item; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative");
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return Objects.equals(item, cartItem.item);
    }

    @Override
    public int hashCode() {
        return Objects.hash(item);
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "item=" + (item != null ? item.getName() : "null") +
                ", quantity=" + quantity +
                '}';
    }
}