package repository;

import model.Restaurant;
import enums.CuisineType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock implementation of RestaurantRepository.
 */
public class MockRestaurantRepository implements RestaurantRepository {
    private static final Map<Integer, Restaurant> restaurants = new HashMap<>();
    private static int nextId = 4;

    static {
        restaurants.put(1, new Restaurant(1, "Bella Italia", "Connaught Place, New Delhi", CuisineType.ITALIAN, 2, 28.6304, 77.2177));
        restaurants.get(1).setRating(4.7);
        
        restaurants.put(2, new Restaurant(2, "Golden Dragon", "Khan Market, New Delhi", CuisineType.CHINESE, 3, 28.6003, 77.2273));
        restaurants.get(2).setRating(4.4);
        
        restaurants.put(3, new Restaurant(3, "The Sweet Shop", "Rajouri Garden, New Delhi", CuisineType.DESSERTS, 2, 28.6415, 77.1215));
        restaurants.get(3).setRating(4.9);
    }

    @Override
    public Restaurant findById(int id) {
        return restaurants.get(id);
    }

    @Override
    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants.values());
    }

    @Override
    public synchronized boolean save(Restaurant restaurant) {
        if (restaurant == null) return false;
        if (restaurant.getId() == 0) {
            restaurant.setId(nextId++);
        }
        restaurants.put(restaurant.getId(), restaurant);
        return true;
    }

    @Override
    public synchronized boolean delete(int id) {
        return restaurants.remove(id) != null;
    }

    @Override
    public List<Restaurant> search(String query) {
        List<Restaurant> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String q = query.toLowerCase();
        for (Restaurant r : restaurants.values()) {
            if (r.getName().toLowerCase().contains(q) || r.getAddress().toLowerCase().contains(q)) {
                results.add(r);
            }
        }
        return results;
    }
}
