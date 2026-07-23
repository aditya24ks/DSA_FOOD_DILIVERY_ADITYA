package service;

import model.Review;
import model.Restaurant;
import repository.ReviewRepository;
import repository.RestaurantRepository;
import repository.RepositoryFactory;
import java.util.List;

/**
 * Service managing customer reviews and ratings recalculations.
 */
public class ReviewService {
    private final ReviewRepository reviewRepo;
    private final RestaurantRepository restaurantRepo;

    public ReviewService() {
        this.reviewRepo = RepositoryFactory.getReviewRepository();
        this.restaurantRepo = RepositoryFactory.getRestaurantRepository();
    }

    public List<Review> getRestaurantReviews(int restaurantId) {
        return reviewRepo.findByRestaurantId(restaurantId);
    }

    public List<Review> getMenuItemReviews(int menuItemId) {
        return reviewRepo.findByMenuItemId(menuItemId);
    }

    /**
     * Submits a review and updates the target restaurant's aggregated average rating.
     */
    public synchronized boolean addReview(Review review) {
        if (review == null) return false;
        boolean saved = reviewRepo.save(review);
        if (saved) {
            // Re-calculate the average restaurant rating
            List<Review> list = reviewRepo.findByRestaurantId(review.getRestaurantId());
            if (!list.isEmpty()) {
                double total = 0.0;
                for (Review r : list) {
                    total += r.getRating();
                }
                double average = total / list.size();
                Restaurant rest = restaurantRepo.findById(review.getRestaurantId());
                if (rest != null) {
                    rest.setRating(average);
                    restaurantRepo.save(rest); // Save updated average
                }
            }
        }
        return saved;
    }
}
