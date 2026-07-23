package repository;

import model.Order;
import enums.OrderStatus;
import java.util.List;

/**
 * Repository interface for managing customer orders and status updates.
 */
public interface OrderRepository {
    Order findById(int id);
    List<Order> findByCustomerId(int customerId);
    List<Order> findByRestaurantId(int restaurantId);
    boolean save(Order order);
    boolean updateStatus(int orderId, OrderStatus status);
    List<Order> findAll();
}
