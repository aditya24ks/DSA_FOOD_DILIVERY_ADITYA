package model;

import java.util.Objects;

/**
 * Represents an item inside a placed Order, capturing historical price data.
 */
public class OrderItem {
    private int id;
    private int orderId;
    private int menuItemId;
    private String itemName;
    private double priceSnapshot;
    private int quantity;

    public OrderItem() {}

    public OrderItem(int id, int orderId, int menuItemId, String itemName, double priceSnapshot, int quantity) {
        this.id = id;
        this.orderId = orderId;
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.priceSnapshot = priceSnapshot;
        this.quantity = quantity;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public double getPriceSnapshot() { return priceSnapshot; }
    public void setPriceSnapshot(double priceSnapshot) { this.priceSnapshot = priceSnapshot; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem that = (OrderItem) o;
        return id == that.id && orderId == that.orderId && menuItemId == that.menuItemId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orderId, menuItemId);
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "itemName='" + itemName + '\'' +
                ", price=" + priceSnapshot +
                ", qty=" + quantity +
                '}';
    }
}