package repository;

import model.MenuItem;
import model.Category;
import enums.FoodCategory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock implementation of MenuRepository.
 */
public class MockMenuRepository implements MenuRepository {
    private static final Map<Integer, MenuItem> menuItems = new HashMap<>();
    private static final List<Category> categories = new ArrayList<>();
    private static int nextItemId = 10;
    private static int nextCategoryId = 7;

    static {
        // Prepopulate Bella Italia Menu (Restaurant ID 1)
        menuItems.put(1, new MenuItem(1, "Margherita Pizza", "Classic cheese and tomato pizza with basil", 299.00, FoodCategory.VEG, 1, "Main Course"));
        menuItems.put(2, new MenuItem(2, "Pasta Carbonara", "Creamy pasta with egg yolk and bacon shreds", 349.00, FoodCategory.NON_VEG, 1, "Main Course"));
        menuItems.put(3, new MenuItem(3, "Garlic Bread", "Toasted bread with herb garlic butter", 129.00, FoodCategory.VEG, 1, "Starters"));
        menuItems.put(4, new MenuItem(4, "Tiramisu", "Classic Italian coffee-flavoured dessert", 199.00, FoodCategory.EGG, 1, "Desserts"));

        // Prepopulate Golden Dragon Menu (Restaurant ID 2)
        menuItems.put(5, new MenuItem(5, "Veg Manchurian", "Deep fried vegetable balls in hot and sour soya gravy", 249.00, FoodCategory.VEG, 2, "Main Course"));
        menuItems.put(6, new MenuItem(6, "Chicken Fried Rice", "Stir-fried rice with egg, chicken shreds, and veggies", 289.00, FoodCategory.NON_VEG, 2, "Main Course"));
        menuItems.put(7, new MenuItem(7, "Spring Rolls", "Crispy wrapper rolls stuffed with minced vegetables", 149.00, FoodCategory.VEG, 2, "Starters"));

        // Prepopulate The Sweet Shop Menu (Restaurant ID 3)
        menuItems.put(8, new MenuItem(8, "Chocolate Fudge Brownie", "Decadent chocolate warm brownie with syrup", 159.00, FoodCategory.EGG, 3, "Desserts"));
        menuItems.put(9, new MenuItem(9, "Gulab Jamun", "Traditional milk-solid spheres in cardamom syrup", 89.00, FoodCategory.VEG, 3, "Desserts"));

        // Prepopulate Categories
        categories.add(new Category(1, "Starters", 1));
        categories.add(new Category(2, "Main Course", 1));
        categories.add(new Category(3, "Desserts", 1));
        categories.add(new Category(4, "Starters", 2));
        categories.add(new Category(5, "Main Course", 2));
        categories.add(new Category(6, "Desserts", 3));
    }

    @Override
    public MenuItem findItemById(int id) {
        return menuItems.get(id);
    }

    @Override
    public List<MenuItem> findItemsByRestaurantId(int restaurantId) {
        List<MenuItem> list = new ArrayList<>();
        for (MenuItem item : menuItems.values()) {
            if (item.getRestaurantId() == restaurantId) {
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public synchronized boolean saveItem(MenuItem item) {
        if (item == null) return false;
        if (item.getId() == 0) {
            item.setId(nextItemId++);
        }
        menuItems.put(item.getId(), item);
        return true;
    }

    @Override
    public synchronized boolean deleteItem(int id) {
        return menuItems.remove(id) != null;
    }

    @Override
    public List<Category> findCategoriesByRestaurantId(int restaurantId) {
        List<Category> list = new ArrayList<>();
        for (Category c : categories) {
            if (c.getRestaurantId() == restaurantId) {
                list.add(c);
            }
        }
        return list;
    }

    @Override
    public synchronized boolean saveCategory(Category category) {
        if (category == null) return false;
        if (category.getId() == 0) {
            category.setId(nextCategoryId++);
        }
        categories.add(category);
        return true;
    }
}
