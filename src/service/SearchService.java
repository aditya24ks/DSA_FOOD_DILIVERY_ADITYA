package service;

import model.Restaurant;
import model.MenuItem;
import enums.CuisineType;
import enums.FoodCategory;
import enums.RestaurantStatus;
import interfaces.Searchable;
import repository.RestaurantRepository;
import repository.MenuRepository;
import repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Service representing the search, filtering, and sorting engine.
 */
public class SearchService implements Searchable {
    private final RestaurantRepository restaurantRepo;
    private final MenuRepository menuRepo;

    public SearchService() {
        this.restaurantRepo = RepositoryFactory.getRestaurantRepository();
        this.menuRepo = RepositoryFactory.getMenuRepository();
    }

    @Override
    public List<Restaurant> searchRestaurants(String query) {
        List<Restaurant> list = restaurantRepo.search(query);
        for (Restaurant r : list) {
            r.setMenu(menuRepo.findItemsByRestaurantId(r.getId()));
        }
        return list;
    }

    @Override
    public List<MenuItem> searchFood(String query) {
        List<MenuItem> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }
        String q = query.toLowerCase();
        // Retrieve all restaurants and menu items to search
        List<Restaurant> restaurants = restaurantRepo.findAll();
        for (Restaurant r : restaurants) {
            List<MenuItem> items = menuRepo.findItemsByRestaurantId(r.getId());
            for (MenuItem item : items) {
                if (item.getName().toLowerCase().contains(q) || item.getDescription().toLowerCase().contains(q)) {
                    results.add(item);
                }
            }
        }
        return results;
    }

    @Override
    public List<Restaurant> filterRestaurants(CuisineType cuisine, Double minRating, Double maxPrice, Boolean vegOnly) {
        List<Restaurant> list = getAllWithMenus();
        List<Restaurant> filtered = new ArrayList<>();

        for (Restaurant r : list) {
            // Filter by Cuisine
            if (cuisine != null && r.getCuisine() != cuisine) {
                continue;
            }
            // Filter by Rating
            if (minRating != null && r.getRating() < minRating) {
                continue;
            }
            
            // Filter by Veg Only and Price Limit
            boolean matchVeg = true;
            boolean matchPrice = true;
            
            double averagePrice = 0.0;
            int count = 0;
            boolean hasVeg = false;

            for (MenuItem item : r.getMenu()) {
                averagePrice += item.getPrice();
                count++;
                if (item.getFoodCategory() == FoodCategory.VEG) {
                    hasVeg = true;
                }
            }
            
            if (count > 0) {
                averagePrice /= count;
            }

            if (maxPrice != null && averagePrice > maxPrice) {
                matchPrice = false;
            }
            if (vegOnly != null && vegOnly && !hasVeg) {
                matchVeg = false;
            }

            if (matchVeg && matchPrice) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    @Override
    public List<Restaurant> sortRestaurants(List<Restaurant> restaurants, String sortBy) {
        if (restaurants == null || sortBy == null) return restaurants;
        List<Restaurant> sorted = new ArrayList<>(restaurants);

        switch (sortBy.toLowerCase().trim()) {
            case "rating":
                sorted.sort((r1, r2) -> Double.compare(r2.getRating(), r1.getRating())); // Descending
                break;
            case "price_low":
                sorted.sort(Comparator.comparingDouble(this::getAveragePrice)); // Ascending
                break;
            case "price_high":
                sorted.sort((r1, r2) -> Double.compare(getAveragePrice(r2), getAveragePrice(r1))); // Descending
                break;
            case "name":
                sorted.sort(Comparator.comparing(Restaurant::getName));
                break;
            default:
                // default sort by operational status (Open restaurants first)
                sorted.sort((r1, r2) -> {
                    if (r1.getStatus() == RestaurantStatus.OPEN && r2.getStatus() == RestaurantStatus.CLOSED) return -1;
                    if (r1.getStatus() == RestaurantStatus.CLOSED && r2.getStatus() == RestaurantStatus.OPEN) return 1;
                    return Double.compare(r2.getRating(), r1.getRating());
                });
                break;
        }
        return sorted;
    }

    private double getAveragePrice(Restaurant r) {
        if (r.getMenu() == null || r.getMenu().isEmpty()) return 0.0;
        double sum = 0.0;
        for (MenuItem item : r.getMenu()) {
            sum += item.getPrice();
        }
        return sum / r.getMenu().size();
    }

    private List<Restaurant> getAllWithMenus() {
        List<Restaurant> list = restaurantRepo.findAll();
        for (Restaurant r : list) {
            r.setMenu(menuRepo.findItemsByRestaurantId(r.getId()));
        }
        return list;
    }
}
