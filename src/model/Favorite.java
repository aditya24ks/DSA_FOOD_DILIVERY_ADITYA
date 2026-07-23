package model;

import java.util.Objects;

/**
 * Represents a saved favorite restaurant or dish for a customer.
 */
public class Favorite {
    private int id;
    private int customerId;
    private Integer restaurantId; // null if favorite is a food item
    private Integer menuItemId;   // null if favorite is a restaurant

    public Favorite() {}

    public Favorite(int id, int customerId, Integer restaurantId, Integer menuItemId) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.menuItemId = menuItemId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Integer getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Integer restaurantId) { this.restaurantId = restaurantId; }

    public Integer getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Integer menuItemId) { this.menuItemId = menuItemId; }

    public boolean isRestaurant() {
        return restaurantId != null;
    }

    public boolean isFoodItem() {
        return menuItemId != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Favorite favorite = (Favorite) o;
        return id == favorite.id && customerId == favorite.customerId && Objects.equals(restaurantId, favorite.restaurantId) && Objects.equals(menuItemId, favorite.menuItemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, restaurantId, menuItemId);
    }

    @Override
    public String toString() {
        return "Favorite{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", restaurantId=" + restaurantId +
                ", menuItemId=" + menuItemId +
                '}';
    }
}
