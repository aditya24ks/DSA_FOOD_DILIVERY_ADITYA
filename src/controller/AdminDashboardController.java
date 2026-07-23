package controller;

import enums.UserRole;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Person;
import model.Restaurant;
import service.AdminService;
import service.AnalyticsService;
import service.AuthenticationService;
import service.RestaurantService;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Admin Control dashboard.
 */
public class AdminDashboardController implements Initializable {

    @FXML private Label revenueLabel;
    @FXML private Label usersCountLabel;
    @FXML private Label restaurantsCountLabel;
    @FXML private ListView<Person> usersListView;
    @FXML private ListView<Restaurant> restaurantsListView;

    private final AdminService adminService = new AdminService();
    private final RestaurantService restaurantService = new RestaurantService();
    private final AnalyticsService analyticsService = new AnalyticsService();
    
    private Person activeAdmin;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        activeAdmin = AuthenticationService.getCurrentUser();

        // 1. Users List Cell Factory
        usersListView.setCellFactory(param -> new ListCell<Person>() {
            @Override
            protected void updateItem(Person item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                card.setPrefHeight(60);

                VBox details = new VBox(3);
                Label name = new Label(item.getName() + " (" + item.getRole().name() + ")");
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                Label email = new Label("📧 " + item.getEmail() + " | 📞 " + item.getPhone());
                email.getStyleClass().add("subtitle");
                details.getChildren().addAll(name, email);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                Button banBtn = new Button("Ban User");
                banBtn.setStyle("-fx-background-color: #e23744; -fx-text-fill: white; -fx-font-weight: bold;");
                
                // Disable banning yourself
                if (activeAdmin != null && item.getId() == activeAdmin.getId()) {
                    banBtn.setDisable(true);
                }

                banBtn.setOnAction(event -> {
                    adminService.banUser(item.getId());
                    refreshDashboard();
                });

                card.getChildren().addAll(details, filler, banBtn);
                setGraphic(card);
            }
        });

        // 2. Restaurants List Cell Factory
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
                card.setPrefHeight(65);

                VBox details = new VBox(3);
                Label name = new Label(item.getName());
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                Label detailsLabel = new Label("📍 " + item.getAddress() + " | Cuisine: " + item.getCuisine().name());
                detailsLabel.getStyleClass().add("subtitle");
                details.getChildren().addAll(name, detailsLabel);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                Button deleteBtn = new Button("Delete");
                deleteBtn.setStyle("-fx-background-color: #333333; -fx-text-fill: white;");
                deleteBtn.setOnAction(event -> {
                    adminService.deleteRestaurant(item.getId());
                    refreshDashboard();
                });

                card.getChildren().addAll(details, filler, deleteBtn);
                setGraphic(card);
            }
        });

        refreshDashboard();
    }

    private void refreshDashboard() {
        // Load statistics
        double totalRevenue = analyticsService.getTotalRevenue();
        int usersCount = adminService.getAllUsers().size();
        int restaurantsCount = restaurantService.getAllRestaurants().size();

        revenueLabel.setText("Rs. " + String.format("%.2f", totalRevenue));
        usersCountLabel.setText(String.valueOf(usersCount));
        restaurantsCountLabel.setText(String.valueOf(restaurantsCount));

        // Load list items
        usersListView.getItems().setAll(adminService.getAllUsers());
        restaurantsListView.getItems().setAll(restaurantService.getAllRestaurants());
    }
}
