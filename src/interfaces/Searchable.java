package interfaces;

import model.Restaurant;
import model.MenuItem;
import enums.CuisineType;
import java.util.List;

/**
 * Interface representing searching, filtering, and sorting capabilities.
 */
public interface Searchable {
    List<Restaurant> searchRestaurants(String query);
    List<MenuItem> searchFood(String query);
    List<Restaurant> filterRestaurants(CuisineType cuisine, Double minRating, Double maxPrice, Boolean vegOnly);
    List<Restaurant> sortRestaurants(List<Restaurant> restaurants, String sortBy);
}
