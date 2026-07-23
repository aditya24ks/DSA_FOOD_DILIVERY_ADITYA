package service;

import model.Order;
import model.Delivery;
import model.Person;
import model.Customer;
import model.DeliveryPartner;
import enums.OrderStatus;
import enums.DeliveryStatus;
import enums.NotificationType;
import repository.RepositoryFactory;

/**
 * Multi-threaded simulation engine representing order cooking steps and driver tracking.
 */
public class SimulationEngine {

    /**
     * Spawns background tasks to simulate cooking and delivery routes for an order.
     */
    public static void startSimulation(Order order) {
        new Thread(() -> {
            try {
                NotificationService ns = new NotificationService();
                DeliveryService ds = new DeliveryService();
                
                Person customer = RepositoryFactory.getCustomerRepository().findById(order.getCustomerId());
                
                // 1. Restaurant Accepts Order
                Thread.sleep(3000); // 3 seconds decision delay
                order.setStatus(OrderStatus.ACCEPTED);
                RepositoryFactory.getOrderRepository().updateStatus(order.getId(), OrderStatus.ACCEPTED);
                ns.sendNotification(customer, "Order Accepted", "Your order has been accepted by " + order.getRestaurantName(), NotificationType.ORDER_STATUS);
                
                // 2. Kitchen prepares order
                Thread.sleep(4000); // 4 seconds cooking delay
                order.setStatus(OrderStatus.PREPARING);
                RepositoryFactory.getOrderRepository().updateStatus(order.getId(), OrderStatus.PREPARING);
                ns.sendNotification(customer, "Food Preparing", "The kitchen is preparing your delicious meal!", NotificationType.ORDER_STATUS);
                
                // 3. Packed
                Thread.sleep(4000); // 4 seconds packing delay
                order.setStatus(OrderStatus.PACKED);
                RepositoryFactory.getOrderRepository().updateStatus(order.getId(), OrderStatus.PACKED);
                ns.sendNotification(customer, "Order Packed", "Your food is packed and ready for pick up.", NotificationType.ORDER_STATUS);
                
                // 4. Delivery Partner Assigned and Picked Up
                Delivery delivery = ds.allocateDeliveryPartner(order);
                if (delivery != null) {
                    DeliveryPartner dp = ds.getPartner(delivery.getDeliveryPartnerId());
                    ns.sendNotification(customer, "Delivery Assigned", dp.getName() + " is handling your delivery!", NotificationType.ORDER_STATUS);
                    
                    Thread.sleep(3000); // 3 seconds rider pickup delay
                    
                    // Mark picked up & out for delivery
                    ds.updateStatus(delivery.getId(), DeliveryStatus.PICKED_UP);
                    order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
                    RepositoryFactory.getOrderRepository().updateStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY);
                    ns.sendNotification(customer, "Out For Delivery", dp.getName() + " is heading your way!", NotificationType.ORDER_STATUS);
                    
                    // 5. GPS simulation movement (Rider moves towards destination coords)
                    // Start lat: 28.6139 (Rider), End lat: 28.6304 (Bella Italia Connaught place) - let's interpolate
                    double startLat = dp.getLatitude();
                    double startLon = dp.getLongitude();
                    double destLat = startLat + 0.015; // Mock direction coords
                    double destLon = startLon + 0.015;
                    
                    int steps = 5;
                    for (int i = 1; i <= steps; i++) {
                        Thread.sleep(2000); // Update coordinates every 2 seconds
                        double currentLat = startLat + ((destLat - startLat) * i / steps);
                        double currentLon = startLon + ((destLon - startLon) * i / steps);
                        ds.updatePosition(delivery.getId(), currentLat, currentLon);
                    }
                    
                    // 6. Delivered
                    ds.updateStatus(delivery.getId(), DeliveryStatus.DELIVERED);
                    order.setStatus(OrderStatus.DELIVERED);
                    RepositoryFactory.getOrderRepository().updateStatus(order.getId(), OrderStatus.DELIVERED);
                    
                    // Release rider for next tasks
                    ds.updatePartnerStatus(dp.getId(), true);
                    
                    ns.sendNotification(customer, "Order Delivered", "Bon Appetit! Your order has been delivered.", NotificationType.ORDER_STATUS);
                } else {
                    // Fallback if no delivery partner is online
                    Thread.sleep(4000);
                    order.setStatus(OrderStatus.DELIVERED);
                    RepositoryFactory.getOrderRepository().updateStatus(order.getId(), OrderStatus.DELIVERED);
                    ns.sendNotification(customer, "Order Delivered", "Your order has been delivered by restaurant staff.", NotificationType.ORDER_STATUS);
                }
                
            } catch (InterruptedException e) {
                System.err.println("Simulation interrupted: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Exception inside SimulationEngine: " + e.getMessage());
            }
        }).start();
    }
}
