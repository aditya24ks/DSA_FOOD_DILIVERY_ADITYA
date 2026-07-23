package model;

import enums.UserRole;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Delivery Partner in the system.
 */
public class DeliveryPartner extends Person {
    private double rating;
    private boolean isOnline;
    private String vehicleNumber;
    private double latitude;
    private double longitude;
    private List<Delivery> deliveryHistory = new ArrayList<>();

    public DeliveryPartner() {
        super();
        this.role = UserRole.DELIVERY_PARTNER;
        this.rating = 5.0;
        this.isOnline = false;
    }

    public DeliveryPartner(int id, String name, String email, String phone, String password, String vehicleNumber) {
        super(id, name, email, phone, password, UserRole.DELIVERY_PARTNER);
        this.vehicleNumber = vehicleNumber;
        this.isOnline = false;
        this.rating = 5.0;
    }

    // Getters and Setters
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public List<Delivery> getDeliveryHistory() { return deliveryHistory; }
    public void setDeliveryHistory(List<Delivery> deliveryHistory) { this.deliveryHistory = deliveryHistory; }

    public void addDelivery(Delivery delivery) {
        if (delivery != null) {
            this.deliveryHistory.add(delivery);
        }
    }

    @Override
    public String toString() {
        return "DeliveryPartner{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", vehicle='" + vehicleNumber + '\'' +
                ", rating=" + rating +
                ", isOnline=" + isOnline +
                '}';
    }
}