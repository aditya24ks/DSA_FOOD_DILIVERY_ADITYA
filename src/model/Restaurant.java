package model;

import enums.CuisineType;
import enums.RestaurantStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Restaurant in the system.
 */
public class Restaurant {
    private int id;
    private String name;
    private String address;
    private CuisineType cuisine;
    private double rating;
    private RestaurantStatus status;
    private List<MenuItem> menu = new ArrayList<>();
    private int ownerId;
    private double latitude;
    private double longitude;

    public Restaurant() {
        this.status = RestaurantStatus.CLOSED;
        this.rating = 5.0;
    }

    public Restaurant(int id, String name, String address, CuisineType cuisine, int ownerId, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.cuisine = cuisine;
        this.ownerId = ownerId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.rating = 5.0;
        this.status = RestaurantStatus.OPEN;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public CuisineType getCuisine() { return cuisine; }
    public void setCuisine(CuisineType cuisine) { this.cuisine = cuisine; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public RestaurantStatus getStatus() { return status; }
    public void setStatus(RestaurantStatus status) { this.status = status; }

    public List<MenuItem> getMenu() { return menu; }
    public void setMenu(List<MenuItem> menu) { this.menu = menu; }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public void addMenuItem(MenuItem item) {
        if (item != null) {
            this.menu.add(item);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Restaurant that = (Restaurant) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Restaurant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", cuisine=" + cuisine +
                ", rating=" + rating +
                ", status=" + status +
                '}';
    }
}