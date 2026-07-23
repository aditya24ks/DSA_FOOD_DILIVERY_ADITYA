package controller;

import enums.CuisineType;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Customer;
import model.Person;
import model.Restaurant;
import service.AuthenticationService;
import service.RecommendationService;
import service.RestaurantService;
import service.SearchService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller class for the Customer search and homepage listings.
 */
public class HomeController implements Initializable {

    @FXML private TextField searchField;
    @FXML private Button searchBtn;
    @FXML private Button allCuisineBtn;
    @FXML private Button italianCuisineBtn;
    @FXML private Button chineseCuisineBtn;
    @FXML private Button dessertsCuisineBtn;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private VBox recommendationArea;
    @FXML private ListView<Restaurant> restaurantListView;

    private final RestaurantService restaurantService = new RestaurantService();
    private final SearchService searchService = new SearchService();
    private final RecommendationService recommendationService = new RecommendationService();
    
    private List<Restaurant> activeRestaurantsList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configure sort options
        sortComboBox.getItems().setAll("Rating (High to Low)", "Name (A-Z)", "Price (Low to High)", "Price (High to Low)");
        
        // Configure Custom ListCell Renderer for Cards
        restaurantListView.setCellFactory(param -> new ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                
                // Card Box
                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                card.setPrefHeight(90);
                
                VBox textDetails = new VBox(5);
                textDetails.setPrefWidth(420);
                
                Label title = new Label(item.getName());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
                
                Label address = new Label("📍 " + item.getAddress());
                address.getStyleClass().add("subtitle");
                
                Label cuisine = new Label("🍲 Cuisine: " + item.getCuisine().name());
                cuisine.getStyleClass().add("subtitle");
                
                textDetails.getChildren().addAll(title, address, cuisine);
                
                // Rating Badge
                Label ratingBadge = new Label("★ " + item.getRating());
                ratingBadge.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-padding: 3px 8px; -fx-font-weight: bold; -fx-background-radius: 4px;");
                
                // Operational status
                boolean isOpen = item.getStatus() == enums.RestaurantStatus.OPEN;
                Label statusLabel = new Label(isOpen ? "OPEN" : "CLOSED");
                statusLabel.setStyle("-fx-text-fill: " + (isOpen ? "#4caf50" : "#e23744") + "; -fx-font-weight: bold; -fx-font-size: 11px;");
                
                VBox statusBadge = new VBox(5);
                statusBadge.setAlignment(javafx.geometry.Pos.CENTER);
                statusBadge.getChildren().addAll(ratingBadge, statusLabel);
                
                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);
                
                // View Menu Button
                Button menuBtn = new Button("View Menu");
                menuBtn.getStyleClass().add("button");
                menuBtn.setOnAction(event -> {
                    RestaurantDetailController ctrl = NavigationUtils.navigateAndGetController("/resources/fxml/restaurant_detail.fxml");
                    if (ctrl != null) {
                        ctrl.loadRestaurant(item);
                    }
                });
                
                card.getChildren().addAll(textDetails, filler, statusBadge, menuBtn);
                setGraphic(card);
            }
        });

        loadPlatformListings();
    }

    private void loadPlatformListings() {
        activeRestaurantsList = restaurantService.getAllRestaurants();
        restaurantListView.getItems().setAll(activeRestaurantsList);

        // Display personalized recommendations if customer exists
        Person currentUser = AuthenticationService.getCurrentUser();
        if (currentUser instanceof Customer) {
            Customer cust = (Customer) currentUser;
            List<Restaurant> recommended = recommendationService.recommendRestaurants(cust);
            if (!recommended.isEmpty()) {
                recommendationArea.getChildren().removeIf(node -> node instanceof Label && !node.getStyleClass().contains("title"));
                
                // Display top recommended restaurant title
                Label recommendationText = new Label("Check out " + recommended.get(0).getName() + "! Popular choice for " + recommended.get(0).getCuisine());
                recommendationText.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
                recommendationArea.getChildren().add(recommendationText);
            }
        }
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        String q = searchField.getText();
        activeRestaurantsList = searchService.searchRestaurants(q);
        restaurantListView.getItems().setAll(activeRestaurantsList);
    }

    @FXML
    private void handleAllCuisines(ActionEvent event) {
        activeRestaurantsList = restaurantService.getAllRestaurants();
        restaurantListView.getItems().setAll(activeRestaurantsList);
    }

    @FXML
    private void handleItalianCuisine(ActionEvent event) {
        activeRestaurantsList = searchService.filterRestaurants(CuisineType.ITALIAN, null, null, null);
        restaurantListView.getItems().setAll(activeRestaurantsList);
    }

    @FXML
    private void handleChineseCuisine(ActionEvent event) {
        activeRestaurantsList = searchService.filterRestaurants(CuisineType.CHINESE, null, null, null);
        restaurantListView.getItems().setAll(activeRestaurantsList);
    }

    @FXML
    private void handleDessertCuisine(ActionEvent event) {
        activeRestaurantsList = searchService.filterRestaurants(CuisineType.DESSERTS, null, null, null);
        restaurantListView.getItems().setAll(activeRestaurantsList);
    }

    @FXML
    private void handleSortChanged(ActionEvent event) {
        String sort = sortComboBox.getValue();
        if (sort == null) return;
        
        String key = "";
        if (sort.contains("Rating")) key = "rating";
        else if (sort.contains("Name")) key = "name";
        else if (sort.contains("Low to High")) key = "price_low";
        else if (sort.contains("High to Low")) key = "price_high";
        
        activeRestaurantsList = searchService.sortRestaurants(activeRestaurantsList, key);
        restaurantListView.getItems().setAll(activeRestaurantsList);
    }
}
