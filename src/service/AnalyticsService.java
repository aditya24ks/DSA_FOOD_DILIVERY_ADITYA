package service;

import model.Order;
import model.OrderItem;
import repository.OrderRepository;
import repository.RepositoryFactory;
import java.time.LocalDate;
import java.util.*;

/**
 * Service providing platform analytical metrics.
 */
public class AnalyticsService {
    private final OrderRepository orderRepo;

    public AnalyticsService() {
        this.orderRepo = RepositoryFactory.getOrderRepository();
    }

    /**
     * Calculates the grand total revenue of all delivered orders.
     */
    public double getTotalRevenue() {
        double sum = 0.0;
        for (Order o : orderRepo.findAll()) {
            if (o.getStatus() == enums.OrderStatus.DELIVERED) {
                sum += o.getGrandTotal();
            }
        }
        return sum;
    }

    /**
     * Groups orders per calendar day.
     */
    public Map<LocalDate, Integer> getOrdersPerDay() {
        Map<LocalDate, Integer> map = new TreeMap<>();
        for (Order o : orderRepo.findAll()) {
            LocalDate date = o.getOrderTime().toLocalDate();
            map.put(date, map.getOrDefault(date, 0) + 1);
        }
        return map;
    }

    /**
     * Aggregates revenue generated per restaurant.
     */
    public Map<String, Double> getRevenuePerRestaurant() {
        Map<String, Double> map = new HashMap<>();
        for (Order o : orderRepo.findAll()) {
            if (o.getStatus() == enums.OrderStatus.DELIVERED) {
                map.put(o.getRestaurantName(), map.getOrDefault(o.getRestaurantName(), 0.0) + o.getGrandTotal());
            }
        }
        return map;
    }

    /**
     * Tracks total quantity ordered per dish.
     */
    public Map<String, Integer> getBestSellingFood() {
        Map<String, Integer> map = new HashMap<>();
        for (Order o : orderRepo.findAll()) {
            if (o.getStatus() == enums.OrderStatus.DELIVERED) {
                for (OrderItem item : o.getItems()) {
                    map.put(item.getItemName(), map.getOrDefault(item.getItemName(), 0) + item.getQuantity());
                }
            }
        }
        return map;
    }

    /**
     * Tracks customer total checkout expenditures.
     */
    public Map<String, Double> getTopCustomersSpend() {
        Map<String, Double> map = new HashMap<>();
        for (Order o : orderRepo.findAll()) {
            if (o.getStatus() == enums.OrderStatus.DELIVERED) {
                map.put(o.getCustomerName(), map.getOrDefault(o.getCustomerName(), 0.0) + o.getGrandTotal());
            }
        }
        return map;
    }
}
