package service;

import model.Customer;
import model.Restaurant;
import model.MenuItem;
import repository.CustomerRepository;
import repository.RepositoryFactory;

/**
 * Service managing customer favorites collections.
 */
public class FavoriteService {
    private final CustomerRepository customerRepo;
    private final RestaurantService restaurantService;
    private final MenuService menuService;

    public FavoriteService() {
        this.customerRepo = RepositoryFactory.getCustomerRepository();
        this.restaurantService = new RestaurantService();
        this.menuService = new MenuService();
    }

    public boolean addFavoriteRestaurant(int customerId, int restaurantId) {
        model.Person p = customerRepo.findById(customerId);
        if (p instanceof Customer) {
            Customer c = (Customer) p;
            Restaurant r = restaurantService.getRestaurantById(restaurantId);
            if (r != null && !c.getFavoriteRestaurants().contains(r)) {
                c.getFavoriteRestaurants().add(r);
                return customerRepo.update(c);
            }
        }
        return false;
    }

    public boolean removeFavoriteRestaurant(int customerId, int restaurantId) {
        model.Person p = customerRepo.findById(customerId);
        if (p instanceof Customer) {
            Customer c = (Customer) p;
            c.getFavoriteRestaurants().removeIf(r -> r.getId() == restaurantId);
            return customerRepo.update(c);
        }
        return false;
    }

    public boolean addFavoriteFood(int customerId, int menuItemId) {
        model.Person p = customerRepo.findById(customerId);
        if (p instanceof Customer) {
            Customer c = (Customer) p;
            MenuItem item = menuService.getMenuItemById(menuItemId);
            if (item != null && !c.getFavoriteFoods().contains(item)) {
                c.getFavoriteFoods().add(item);
                return customerRepo.update(c);
            }
        }
        return false;
    }

    public boolean removeFavoriteFood(int customerId, int menuItemId) {
        model.Person p = customerRepo.findById(customerId);
        if (p instanceof Customer) {
            Customer c = (Customer) p;
            c.getFavoriteFoods().removeIf(item -> item.getId() == menuItemId);
            return customerRepo.update(c);
        }
        return false;
    }
}
