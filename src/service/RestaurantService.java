package service;

import model.Restaurant;
import repository.RestaurantRepository;
import repository.MenuRepository;
import repository.RepositoryFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Service managing restaurant profiles and listings.
 */
public class RestaurantService {
    private final RestaurantRepository restaurantRepo;
    private final MenuRepository menuRepo;

    public RestaurantService() {
        this.restaurantRepo = RepositoryFactory.getRestaurantRepository();
        this.menuRepo = RepositoryFactory.getMenuRepository();
    }

    /**
     * Gets all restaurants in the system, loading their menus.
     */
    public List<Restaurant> getAllRestaurants() {
        List<Restaurant> list = restaurantRepo.findAll();
        for (Restaurant r : list) {
            r.setMenu(menuRepo.findItemsByRestaurantId(r.getId()));
        }
        return list;
    }

    /**
     * Gets restaurant details and full menu.
     */
    public Restaurant getRestaurantById(int id) {
        Restaurant r = restaurantRepo.findById(id);
        if (r != null) {
            r.setMenu(menuRepo.findItemsByRestaurantId(r.getId()));
        }
        return r;
    }

    /**
     * Registers a new restaurant profile.
     */
    public boolean registerRestaurant(Restaurant r) {
        return restaurantRepo.save(r);
    }

    /**
     * Updates an existing restaurant profile.
     */
    public boolean updateRestaurant(Restaurant r) {
        return restaurantRepo.save(r);
    }

    /**
     * Gets all restaurants owned by a specific partner.
     */
    public List<Restaurant> getRestaurantsByOwner(int ownerId) {
        List<Restaurant> results = new ArrayList<>();
        for (Restaurant r : getAllRestaurants()) {
            if (r.getOwnerId() == ownerId) {
                results.add(r);
            }
        }
        return results;
    }
}
