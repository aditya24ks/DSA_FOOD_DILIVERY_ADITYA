package service;

import model.MenuItem;
import model.Category;
import repository.MenuRepository;
import repository.RepositoryFactory;
import java.util.List;

/**
 * Service managing categories and menu items configurations.
 */
public class MenuService {
    private final MenuRepository menuRepo;

    public MenuService() {
        this.menuRepo = RepositoryFactory.getMenuRepository();
    }

    public MenuItem getMenuItemById(int id) {
        return menuRepo.findItemById(id);
    }

    public List<MenuItem> getMenuItemsByRestaurant(int restaurantId) {
        return menuRepo.findItemsByRestaurantId(restaurantId);
    }

    public boolean saveMenuItem(MenuItem item) {
        return menuRepo.saveItem(item);
    }

    public boolean deleteMenuItem(int id) {
        return menuRepo.deleteItem(id);
    }

    public List<Category> getCategoriesByRestaurant(int restaurantId) {
        return menuRepo.findCategoriesByRestaurantId(restaurantId);
    }

    public boolean addCategory(Category category) {
        return menuRepo.saveCategory(category);
    }
}
