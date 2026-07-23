package model;

import java.util.Objects;

/**
 * Represents a Customer Address in the system.
 */
public class Address {
    private int id;
    private int customerId;
    private String streetAddress;
    private String city;
    private String zipCode;
    private String label; // e.g., "Home", "Work", "Other"

    public Address() {}

    public Address(int id, int customerId, String streetAddress, String city, String zipCode, String label) {
        this.id = id;
        this.customerId = customerId;
        this.streetAddress = streetAddress;
        this.city = city;
        this.zipCode = zipCode;
        this.label = label;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Address address = (Address) o;
        return id == address.id && customerId == address.customerId && Objects.equals(streetAddress, address.streetAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, streetAddress);
    }

    @Override
    public String toString() {
        return streetAddress + ", " + city + " (" + label + ")";
    }
}