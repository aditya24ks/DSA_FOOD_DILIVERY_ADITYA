package repository;

import model.MenuItem;
import model.Category;
import java.util.List;

/**
 * Repository interface for managing categories and menu items.
 */
public interface MenuRepository {
    MenuItem findItemById(int id);
    List<MenuItem> findItemsByRestaurantId(int restaurantId);
    boolean saveItem(MenuItem item);
    boolean deleteItem(int id);
    List<Category> findCategoriesByRestaurantId(int restaurantId);
    boolean saveCategory(Category category);
}
