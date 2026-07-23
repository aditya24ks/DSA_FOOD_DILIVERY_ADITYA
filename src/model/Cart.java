package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the Customer's active shopping cart.
 */
public class Cart {
    private int id;
    private int customerId;
    private List<CartItem> items = new ArrayList<>();

    public Cart() {}

    public Cart(Customer customer) {
        this.customerId = customer.getId();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public void addItem(MenuItem item, int quantity) {
        if (item == null || quantity <= 0) return;
        
        // Check if item is from a different restaurant. Zomato carts can only hold items from 1 restaurant at a time.
        if (!items.isEmpty()) {
            int currentRestaurantId = items.get(0).getItem().getRestaurantId();
            if (item.getRestaurantId() != currentRestaurantId) {
                // Clear the cart if adding from a different restaurant
                items.clear();
            }
        }

        for (CartItem cartItem : items) {
            if (cartItem.getItem().equals(item)) {
                cartItem.setQuantity(cartItem.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(item, quantity));
    }

    public void removeItem(MenuItem item) {
        items.removeIf(cartItem -> cartItem.getItem().equals(item));
    }

    public void updateQuantity(MenuItem item, int quantity) {
        if (quantity <= 0) {
            removeItem(item);
            return;
        }
        for (CartItem cartItem : items) {
            if (cartItem.getItem().equals(item)) {
                cartItem.setQuantity(quantity);
                return;
            }
        }
    }

    public void clear() {
        items.clear();
    }

    public double getSubtotal() {
        double subtotal = 0.0;
        for (CartItem item : items) {
            subtotal += item.getItem().getPrice() * item.getQuantity();
        }
        return subtotal;
    }

    public double getTax() {
        return getSubtotal() * 0.05; // 5% GST
    }

    public double getDeliveryFee() {
        if (items.isEmpty()) return 0.0;
        return 40.0; // Flat Rs. 40 delivery fee
    }

    public double getGrandTotal() {
        if (items.isEmpty()) return 0.0;
        return getSubtotal() + getTax() + getDeliveryFee();
    }

    @Override
    public String toString() {
        return "Cart{" +
                "customerId=" + customerId +
                ", itemsCount=" + items.size() +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}