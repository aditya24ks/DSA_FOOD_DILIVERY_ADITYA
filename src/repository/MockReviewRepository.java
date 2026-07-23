package repository;

import model.Review;
import java.util.ArrayList;
import java.util.List;

/**
 * Mock implementation of ReviewRepository.
 */
public class MockReviewRepository implements ReviewRepository {
    private static final List<Review> reviews = new ArrayList<>();
    private static int nextId = 4;

    static {
        reviews.add(new Review(1, 6, "Aditya Kumar", 1, 1, 5.0, "Best Margherita in town! Super fresh crust."));
        reviews.add(new Review(2, 7, "Sarah Jenkins", 1, null, 4.0, "Great hospitality and nice Italian vibe."));
        reviews.add(new Review(3, 6, "Aditya Kumar", 2, 6, 4.0, "Fried rice was loaded with chicken, loved it."));
    }

    @Override
    public List<Review> findByRestaurantId(int restaurantId) {
        List<Review> list = new ArrayList<>();
        for (Review r : reviews) {
            if (r.getRestaurantId() == restaurantId && r.getMenuItemId() == null) {
                list.add(r);
            }
        }
        return list;
    }

    @Override
    public List<Review> findByMenuItemId(int menuItemId) {
        List<Review> list = new ArrayList<>();
        for (Review r : reviews) {
            if (r.getMenuItemId() != null && r.getMenuItemId() == menuItemId) {
                list.add(r);
            }
        }
        return list;
    }

    @Override
    public synchronized boolean save(Review review) {
        if (review == null) return false;
        if (review.getId() == 0) {
            review.setId(nextId++);
        }
        reviews.add(review);
        return true;
    }
}
