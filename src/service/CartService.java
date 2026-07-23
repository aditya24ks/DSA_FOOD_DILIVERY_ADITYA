package service;

import model.Cart;
import model.Customer;
import model.MenuItem;

/**
 * Service managing customer active session shopping carts.
 */
public class CartService {

    public void addItemToCart(Customer customer, MenuItem item, int quantity) {
        if (customer != null && customer.getCart() != null) {
            customer.getCart().addItem(item, quantity);
        }
    }

    public void removeItemFromCart(Customer customer, MenuItem item) {
        if (customer != null && customer.getCart() != null) {
            customer.getCart().removeItem(item);
        }
    }

    public void updateCartItemQuantity(Customer customer, MenuItem item, int quantity) {
        if (customer != null && customer.getCart() != null) {
            customer.getCart().updateQuantity(item, quantity);
        }
    }

    public void clearCart(Customer customer) {
        if (customer != null && customer.getCart() != null) {
            customer.getCart().clear();
        }
    }

    public Cart getCart(Customer customer) {
        return customer != null ? customer.getCart() : null;
    }
}
