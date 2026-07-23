package repository;

import model.Review;
import java.util.List;

/**
 * Repository interface for managing customer reviews and ratings.
 */
public interface ReviewRepository {
    List<Review> findByRestaurantId(int restaurantId);
    List<Review> findByMenuItemId(int menuItemId);
    boolean save(Review review);
}
