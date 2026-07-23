package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a Review in the system.
 */
public class Review {
    private int id;
    private int customerId;
    private String customerName;
    private int restaurantId;
    private Integer menuItemId; // null if review is for restaurant itself
    private double rating; // 1.0 to 5.0
    private String comment;
    private LocalDate reviewDate;

    public Review() {
        this.reviewDate = LocalDate.now();
    }

    public Review(int id, int customerId, String customerName, int restaurantId, Integer menuItemId, double rating, String comment) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.restaurantId = restaurantId;
        this.menuItemId = menuItemId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = LocalDate.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public Integer getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Integer menuItemId) { this.menuItemId = menuItemId; }

    public double getRating() { return rating; }
    public void setRating(double rating) {
        if (rating < 1.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 1.0 and 5.0");
        }
        this.rating = rating;
    }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDate getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDate reviewDate) { this.reviewDate = reviewDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Review review = (Review) o;
        return id == review.id && customerId == review.customerId && restaurantId == review.restaurantId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, restaurantId);
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rater='" + customerName + '\'' +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                '}';
    }
}