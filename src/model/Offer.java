package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents promotions/campaigns displayed in the home page.
 */
public class Offer {
    private int id;
    private String title;
    private String description;
    private double discountPercentage;
    private Integer restaurantId; // null if platform-wide
    private LocalDate startDate;
    private LocalDate endDate;

    public Offer() {}

    public Offer(int id, String title, String description, double discountPercentage, Integer restaurantId, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.discountPercentage = discountPercentage;
        this.restaurantId = restaurantId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(double discountPercentage) { this.discountPercentage = discountPercentage; }

    public Integer getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Integer restaurantId) { this.restaurantId = restaurantId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return (startDate == null || !today.isBefore(startDate)) && (endDate == null || !today.isAfter(endDate));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Offer offer = (Offer) o;
        return id == offer.id && Double.compare(offer.discountPercentage, discountPercentage) == 0 && Objects.equals(title, offer.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, discountPercentage);
    }

    @Override
    public String toString() {
        return "Offer{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", discount=" + discountPercentage +
                ", restaurantId=" + restaurantId +
                '}';
    }
}
