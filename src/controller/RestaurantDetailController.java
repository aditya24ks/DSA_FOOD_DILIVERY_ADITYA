package controller;

import enums.FoodCategory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Customer;
import model.MenuItem;
import model.Restaurant;
import model.CartItem;
import service.AuthenticationService;
import service.CartService;
import service.FavoriteService;
import service.MenuService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Restaurant details and Menu view.
 */
public class RestaurantDetailController implements Initializable {

    @FXML private Button favoriteBtn;
    @FXML private Label restaurantNameLabel;
    @FXML private Label restaurantAddressLabel;
    @FXML private Label restaurantCuisineLabel;
    @FXML private Label restaurantRatingLabel;
    @FXML private Label statusLabel;
    @FXML private ListView<MenuItem> menuListView;

    private Restaurant activeRestaurant;
    private final MenuService menuService = new MenuService();
    private final CartService cartService = new CartService();
    private final FavoriteService favoriteService = new FavoriteService();
    
    private Customer activeCustomer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof Customer) {
            activeCustomer = (Customer) user;
        }

        // Configure Custom Menu Item Cards
        menuListView.setCellFactory(param -> new ListCell<MenuItem>() {
            @Override
            protected void updateItem(MenuItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                card.setPrefHeight(80);

                // Category Icon
                Label catIcon = new Label(item.getFoodCategory() == FoodCategory.VEG ? "🟢" : "🔴");
                catIcon.setStyle("-fx-font-size: 14px;");

                VBox details = new VBox(5);
                details.setPrefWidth(420);
                Label name = new Label(item.getName());
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                Label desc = new Label(item.getDescription());
                desc.getStyleClass().add("subtitle");
                Label price = new Label("Rs. " + item.getPrice());
                price.setStyle("-fx-text-fill: #e23744; -fx-font-weight: bold;");

                details.getChildren().addAll(name, desc, price);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                // Cart Quantity Buttons
                HBox cartControls = new HBox(10);
                cartControls.setAlignment(javafx.geometry.Pos.CENTER);

                int qty = getCartQuantity(item);
                if (qty == 0) {
                    Button addBtn = new Button("ADD");
                    addBtn.getStyleClass().add("button");
                    addBtn.setOnAction(event -> {
                        cartService.addItemToCart(activeCustomer, item, 1);
                        menuListView.refresh();
                    });
                    cartControls.getChildren().add(addBtn);
                } else {
                    Button decBtn = new Button("-");
                    decBtn.getStyleClass().add("button-secondary");
                    decBtn.setPrefWidth(30);
                    decBtn.setOnAction(event -> {
                        cartService.updateCartItemQuantity(activeCustomer, item, qty - 1);
                        menuListView.refresh();
                    });

                    Label qtyLabel = new Label(String.valueOf(qty));
                    qtyLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 0 5px 0 5px;");

                    Button incBtn = new Button("+");
                    incBtn.getStyleClass().add("button-secondary");
                    incBtn.setPrefWidth(30);
                    incBtn.setOnAction(event -> {
                        cartService.updateCartItemQuantity(activeCustomer, item, qty + 1);
                        menuListView.refresh();
                    });

                    cartControls.getChildren().addAll(decBtn, qtyLabel, incBtn);
                }

                card.getChildren().addAll(catIcon, details, filler, cartControls);
                setGraphic(card);
            }
        });
    }

    /**
     * Loads target restaurant and menu details.
     */
    public void loadRestaurant(Restaurant restaurant) {
        this.activeRestaurant = restaurant;
        if (restaurant == null) return;

        restaurantNameLabel.setText(restaurant.getName());
        restaurantAddressLabel.setText("📍 " + restaurant.getAddress());
        restaurantCuisineLabel.setText("🍲 Cuisine: " + restaurant.getCuisine().name());
        restaurantRatingLabel.setText("★ " + String.format("%.1f", restaurant.getRating()));
        
        boolean isOpen = restaurant.getStatus() == enums.RestaurantStatus.OPEN;
        statusLabel.setText(isOpen ? "OPEN" : "CLOSED");
        statusLabel.setStyle("-fx-text-fill: " + (isOpen ? "#4caf50" : "#e23744") + "; -fx-font-weight: bold;");

        // Set Menu Items
        menuListView.getItems().setAll(menuService.getMenuItemsByRestaurant(restaurant.getId()));

        // Check if favorite
        updateFavoriteButtonState();
    }

    private int getCartQuantity(MenuItem item) {
        if (activeCustomer == null || activeCustomer.getCart() == null) return 0;
        for (CartItem ci : activeCustomer.getCart().getItems()) {
            if (ci.getItem().equals(item)) {
                return ci.getQuantity();
            }
        }
        return 0;
    }

    private void updateFavoriteButtonState() {
        if (activeCustomer != null && activeRestaurant != null) {
            boolean isFav = activeCustomer.getFavoriteRestaurants().contains(activeRestaurant);
            if (isFav) {
                favoriteBtn.setText("♥ Favorited");
            } else {
                favoriteBtn.setText("♡ Add to Favorites");
            }
        }
    }

    @FXML
    private void handleToggleFavorite(ActionEvent event) {
        if (activeCustomer == null || activeRestaurant == null) return;

        boolean isFav = activeCustomer.getFavoriteRestaurants().contains(activeRestaurant);
        if (isFav) {
            favoriteService.removeFavoriteRestaurant(activeCustomer.getId(), activeRestaurant.getId());
        } else {
            favoriteService.addFavoriteRestaurant(activeCustomer.getId(), activeRestaurant.getId());
        }
        updateFavoriteButtonState();
    }

    @FXML
    private void handleBack(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/home.fxml");
    }
}
