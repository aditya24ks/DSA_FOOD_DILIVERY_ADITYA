package service;

import model.Restaurant;
import model.Order;
import model.Customer;
import enums.CuisineType;
import repository.RestaurantRepository;
import repository.OrderRepository;
import repository.RepositoryFactory;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service providing personalized restaurant recommendations based on cuisine preferences.
 */
public class RecommendationService {
    private final RestaurantService restaurantService;
    private final OrderService orderService;

    public RecommendationService() {
        this.restaurantService = new RestaurantService();
        this.orderService = new OrderService();
    }

    /**
     * Recommends restaurants for a customer by checking their order history and favorite cuisines.
     */
    public List<Restaurant> recommendRestaurants(Customer customer) {
        List<Restaurant> all = restaurantService.getAllRestaurants();
        if (customer == null) {
            // Sort by highest rating if guest
            all.sort((r1, r2) -> Double.compare(r2.getRating(), r1.getRating()));
            return all;
        }

        List<Order> orders = orderService.getCustomerOrders(customer.getId());
        if (orders.isEmpty()) {
            // Sort by highest rating
            all.sort((r1, r2) -> Double.compare(r2.getRating(), r1.getRating()));
            return all;
        }

        // Identify most ordered cuisines
        Map<CuisineType, Integer> cuisineCounts = new HashMap<>();
        for (Order o : orders) {
            Restaurant r = restaurantService.getRestaurantById(o.getRestaurantId());
            if (r != null) {
                cuisineCounts.put(r.getCuisine(), cuisineCounts.getOrDefault(r.getCuisine(), 0) + 1);
            }
        }

        final List<CuisineType> favoriteCuisines = cuisineCounts.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (favoriteCuisines.isEmpty()) {
            all.sort((r1, r2) -> Double.compare(r2.getRating(), r1.getRating()));
            return all;
        }

        // Sort based on cuisine matches first, then rating
        all.sort((r1, r2) -> {
            int idx1 = favoriteCuisines.indexOf(r1.getCuisine());
            int idx2 = favoriteCuisines.indexOf(r2.getCuisine());
            
            double score1 = r1.getRating() + (idx1 != -1 ? (favoriteCuisines.size() - idx1) * 2.0 : 0.0);
            double score2 = r2.getRating() + (idx2 != -1 ? (favoriteCuisines.size() - idx2) * 2.0 : 0.0);
            
            return Double.compare(score2, score1);
        });

        return all;
    }
}
