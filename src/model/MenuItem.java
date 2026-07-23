package model;

import enums.FoodCategory;
import java.util.Objects;

/**
 * Represents a Food Item/MenuItem in the system.
 */
public class MenuItem {
    private int id;
    private String name;
    private String description;
    private double price;
    private FoodCategory foodCategory;
    private boolean isAvailable;
    private int restaurantId;
    private String categoryName; // e.g., "Starters", "Main Course"

    public MenuItem() {
        this.isAvailable = true;
    }

    public MenuItem(int id, String name, String description, double price, FoodCategory foodCategory, int restaurantId, String categoryName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.foodCategory = foodCategory;
        this.restaurantId = restaurantId;
        this.categoryName = categoryName;
        this.isAvailable = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.price = price;
    }

    public FoodCategory getFoodCategory() { return foodCategory; }
    public void setFoodCategory(FoodCategory foodCategory) { this.foodCategory = foodCategory; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuItem menuItem = (MenuItem) o;
        return id == menuItem.id && restaurantId == menuItem.restaurantId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, restaurantId);
    }

    @Override
    public String toString() {
        return "MenuItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category='" + categoryName + '\'' +
                ", available=" + isAvailable +
                '}';
    }
}