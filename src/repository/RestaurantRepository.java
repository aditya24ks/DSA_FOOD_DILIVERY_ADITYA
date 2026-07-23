package repository;

import model.Restaurant;
import java.util.List;

/**
 * Repository interface for managing Restaurant persistence.
 */
public interface RestaurantRepository {
    Restaurant findById(int id);
    List<Restaurant> findAll();
    boolean save(Restaurant restaurant);
    boolean delete(int id);
    List<Restaurant> search(String query);
}
