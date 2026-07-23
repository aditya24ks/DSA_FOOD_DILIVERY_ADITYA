package model;

import enums.UserRole;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Customer in the system.
 */
public class Customer extends Person {
    private Wallet wallet;
    private Cart cart;
    private List<Order> orders = new ArrayList<>();
    private List<Address> addresses = new ArrayList<>();
    private List<Restaurant> favoriteRestaurants = new ArrayList<>();
    private List<MenuItem> favoriteFoods = new ArrayList<>();

    public Customer() {
        super();
        this.role = UserRole.CUSTOMER;
        this.cart = new Cart(this);
        this.wallet = new Wallet(this);
    }

    public Customer(int id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password, UserRole.CUSTOMER);
        this.cart = new Cart(this);
        this.wallet = new Wallet(this);
    }

    // Getters and Setters
    public Wallet getWallet() { return wallet; }
    public void setWallet(Wallet wallet) { this.wallet = wallet; }

    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }

    public List<Address> getAddresses() { return addresses; }
    public void setAddresses(List<Address> addresses) { this.addresses = addresses; }

    public List<Restaurant> getFavoriteRestaurants() { return favoriteRestaurants; }
    public void setFavoriteRestaurants(List<Restaurant> favoriteRestaurants) { this.favoriteRestaurants = favoriteRestaurants; }

    public List<MenuItem> getFavoriteFoods() { return favoriteFoods; }
    public void setFavoriteFoods(List<MenuItem> favoriteFoods) { this.favoriteFoods = favoriteFoods; }

    public void addAddress(Address address) {
        if (address != null) {
            this.addresses.add(address);
        }
    }

    public void addOrder(Order order) {
        if (order != null) {
            this.orders.add(order);
        }
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", walletBalance=" + (wallet != null ? wallet.getBalance() : 0.0) +
                '}';
    }
}