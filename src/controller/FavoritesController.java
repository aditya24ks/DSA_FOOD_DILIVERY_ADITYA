package controller;

import enums.FoodCategory;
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
import service.AuthenticationService;
import service.CartService;
import service.FavoriteService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Customer's Favorites screen.
 */
public class FavoritesController implements Initializable {

    @FXML private ListView<Restaurant> restaurantsListView;
    @FXML private ListView<MenuItem> dishesListView;

    private final FavoriteService favoriteService = new FavoriteService();
    private final CartService cartService = new CartService();
    private Customer activeCustomer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof Customer) {
            activeCustomer = (Customer) user;
        }

        // 1. Restaurant List Cell Factory
        restaurantsListView.setCellFactory(param -> new ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                card.setPrefHeight(75);

                VBox details = new VBox(5);
                Label title = new Label(item.getName());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                Label address = new Label("📍 " + item.getAddress());
                address.getStyleClass().add("subtitle");
                details.getChildren().addAll(title, address);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                Button viewMenuBtn = new Button("View Menu");
                viewMenuBtn.getStyleClass().add("button");
                viewMenuBtn.setOnAction(event -> {
                    RestaurantDetailController ctrl = NavigationUtils.navigateAndGetController("/resources/fxml/restaurant_detail.fxml");
                    if (ctrl != null) {
                        ctrl.loadRestaurant(item);
                    }
                });

                Button removeBtn = new Button("💔");
                removeBtn.getStyleClass().add("button-secondary");
                removeBtn.setOnAction(event -> {
                    favoriteService.removeFavoriteRestaurant(activeCustomer.getId(), item.getId());
                    loadFavorites();
                });

                card.getChildren().addAll(details, filler, viewMenuBtn, removeBtn);
                setGraphic(card);
            }
        });

        // 2. Dish List Cell Factory
        dishesListView.setCellFactory(param -> new ListCell<MenuItem>() {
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
                card.setPrefHeight(75);

                Label catIcon = new Label(item.getFoodCategory() == FoodCategory.VEG ? "🟢" : "🔴");
                catIcon.setStyle("-fx-font-size: 12px;");

                VBox details = new VBox(5);
                Label name = new Label(item.getName());
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                Label price = new Label("Rs. " + item.getPrice());
                price.setStyle("-fx-text-fill: #e23744; -fx-font-weight: bold;");
                details.getChildren().addAll(name, price);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                Button addBtn = new Button("Add to Cart");
                addBtn.getStyleClass().add("button");
                addBtn.setOnAction(event -> {
                    cartService.addItemToCart(activeCustomer, item, 1);
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                    alert.setTitle("Zomato Clone");
                    alert.setHeaderText(null);
                    alert.setContentText("Added " + item.getName() + " to your cart!");
                    alert.showAndWait();
                });

                Button removeBtn = new Button("💔");
                removeBtn.getStyleClass().add("button-secondary");
                removeBtn.setOnAction(event -> {
                    favoriteService.removeFavoriteFood(activeCustomer.getId(), item.getId());
                    loadFavorites();
                });

                card.getChildren().addAll(catIcon, details, filler, addBtn, removeBtn);
                setGraphic(card);
            }
        });

        loadFavorites();
    }

    private void loadFavorites() {
        if (activeCustomer == null) return;
        restaurantsListView.getItems().setAll(activeCustomer.getFavoriteRestaurants());
        dishesListView.getItems().setAll(activeCustomer.getFavoriteFoods());
    }
}
