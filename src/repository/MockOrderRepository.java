package repository;

import model.Order;
import enums.OrderStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock implementation of OrderRepository.
 */
public class MockOrderRepository implements OrderRepository {
    private static final Map<Integer, Order> orders = new HashMap<>();
    private static int nextId = 1;

    @Override
    public Order findById(int id) {
        return orders.get(id);
    }

    @Override
    public List<Order> findByCustomerId(int customerId) {
        List<Order> list = new ArrayList<>();
        for (Order o : orders.values()) {
            if (o.getCustomerId() == customerId) {
                list.add(o);
            }
        }
        return list;
    }

    @Override
    public List<Order> findByRestaurantId(int restaurantId) {
        List<Order> list = new ArrayList<>();
        for (Order o : orders.values()) {
            if (o.getRestaurantId() == restaurantId) {
                list.add(o);
            }
        }
        return list;
    }

    @Override
    public synchronized boolean save(Order order) {
        if (order == null) return false;
        if (order.getId() == 0) {
            order.setId(nextId++);
        }
        orders.put(order.getId(), order);
        return true;
    }

    @Override
    public synchronized boolean updateStatus(int orderId, OrderStatus status) {
        Order o = orders.get(orderId);
        if (o != null) {
            o.setStatus(status);
            return true;
        }
        return false;
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }
}
