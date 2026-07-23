package model;

import java.util.Objects;

/**
 * Represents a menu category for a restaurant (e.g., Starters, Main Course).
 */
public class Category {
    private int id;
    private String name;
    private int restaurantId;

    public Category() {}

    public Category(int id, String name, int restaurantId) {
        this.id = id;
        this.name = name;
        this.restaurantId = restaurantId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return id == category.id && restaurantId == category.restaurantId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, restaurantId);
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", restaurantId=" + restaurantId +
                '}';
    }
}
