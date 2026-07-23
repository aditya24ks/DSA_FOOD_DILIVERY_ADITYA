package service;

import model.Person;
import model.Restaurant;
import model.DeliveryPartner;
import repository.CustomerRepository;
import repository.RestaurantRepository;
import repository.DeliveryRepository;
import repository.RepositoryFactory;
import java.util.List;

/**
 * Service managing admin configurations, user suspensions, and listings.
 */
public class AdminService {
    private final CustomerRepository customerRepo;
    private final RestaurantRepository restaurantRepo;
    private final DeliveryRepository deliveryRepo;

    public AdminService() {
        this.customerRepo = RepositoryFactory.getCustomerRepository();
        this.restaurantRepo = RepositoryFactory.getRestaurantRepository();
        this.deliveryRepo = RepositoryFactory.getDeliveryRepository();
    }

    public List<Person> getAllUsers() {
        return customerRepo.findAll();
    }

    public boolean banUser(int userId) {
        return customerRepo.delete(userId);
    }

    public boolean deleteRestaurant(int restaurantId) {
        return restaurantRepo.delete(restaurantId);
    }
}
