package model;

import enums.DeliveryStatus;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a Delivery task assigned to a Delivery Partner.
 */
public class Delivery {
    private int id;
    private int orderId;
    private int deliveryPartnerId;
    private String deliveryPartnerName;
    private String deliveryPartnerPhone;
    private DeliveryStatus status;
    private double currentLatitude;
    private double currentLongitude;
    private LocalDateTime assignedTime;
    private LocalDateTime deliveredTime;

    public Delivery() {
        this.status = DeliveryStatus.PENDING;
        this.assignedTime = LocalDateTime.now();
    }

    public Delivery(int id, int orderId, int deliveryPartnerId, String deliveryPartnerName, String deliveryPartnerPhone, double currentLatitude, double currentLongitude) {
        this.id = id;
        this.orderId = orderId;
        this.deliveryPartnerId = deliveryPartnerId;
        this.deliveryPartnerName = deliveryPartnerName;
        this.deliveryPartnerPhone = deliveryPartnerPhone;
        this.status = DeliveryStatus.ASSIGNED;
        this.currentLatitude = currentLatitude;
        this.currentLongitude = currentLongitude;
        this.assignedTime = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getDeliveryPartnerId() { return deliveryPartnerId; }
    public void setDeliveryPartnerId(int deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }

    public String getDeliveryPartnerName() { return deliveryPartnerName; }
    public void setDeliveryPartnerName(String deliveryPartnerName) { this.deliveryPartnerName = deliveryPartnerName; }

    public String getDeliveryPartnerPhone() { return deliveryPartnerPhone; }
    public void setDeliveryPartnerPhone(String deliveryPartnerPhone) { this.deliveryPartnerPhone = deliveryPartnerPhone; }

    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }

    public double getCurrentLatitude() { return currentLatitude; }
    public void setCurrentLatitude(double currentLatitude) { this.currentLatitude = currentLatitude; }

    public double getCurrentLongitude() { return currentLongitude; }
    public void setCurrentLongitude(double currentLongitude) { this.currentLongitude = currentLongitude; }

    public LocalDateTime getAssignedTime() { return assignedTime; }
    public void setAssignedTime(LocalDateTime assignedTime) { this.assignedTime = assignedTime; }

    public LocalDateTime getDeliveredTime() { return deliveredTime; }
    public void setDeliveredTime(LocalDateTime deliveredTime) { this.deliveredTime = deliveredTime; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Delivery delivery = (Delivery) o;
        return id == delivery.id && orderId == delivery.orderId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orderId);
    }

    @Override
    public String toString() {
        return "Delivery{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", partner='" + deliveryPartnerName + '\'' +
                ", status=" + status +
                '}';
    }
}
