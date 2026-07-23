package model;

import enums.UserRole;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Restaurant Owner in the system.
 */
public class RestaurantOwner extends Person {
    private List<Restaurant> restaurants = new ArrayList<>();

    public RestaurantOwner() {
        super();
        this.role = UserRole.RESTAURANT_OWNER;
    }

    public RestaurantOwner(int id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password, UserRole.RESTAURANT_OWNER);
    }

    public List<Restaurant> getRestaurants() { return restaurants; }
    public void setRestaurants(List<Restaurant> restaurants) { this.restaurants = restaurants; }

    public void addRestaurant(Restaurant restaurant) {
        if (restaurant != null) {
            this.restaurants.add(restaurant);
        }
    }

    @Override
    public String toString() {
        return "RestaurantOwner{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", restaurantsCount=" + restaurants.size() +
                '}';
    }
}