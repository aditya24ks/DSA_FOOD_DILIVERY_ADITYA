package controller;

import enums.OrderStatus;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Order;
import model.OrderItem;
import model.Restaurant;
import model.RestaurantOwner;
import service.AuthenticationService;
import service.OrderService;
import service.RestaurantService;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller class for the Restaurant Owner dashboard view.
 */
public class OwnerDashboardController implements Initializable {

    @FXML private Label revenueLabel;
    @FXML private Label salesCountLabel;
    @FXML private ListView<Order> ordersListView;

    private final OrderService orderService = new OrderService();
    private final RestaurantService restaurantService = new RestaurantService();
    private RestaurantOwner activeOwner;
    private List<Restaurant> ownedRestaurants;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof RestaurantOwner) {
            activeOwner = (RestaurantOwner) user;
            ownedRestaurants = restaurantService.getRestaurantsByOwner(activeOwner.getId());
        }

        // Configure Custom Order Cell rendering
        ordersListView.setCellFactory(param -> new ListCell<Order>() {
            @Override
            protected void updateItem(Order item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                card.setPrefHeight(90);

                VBox details = new VBox(5);
                details.setPrefWidth(420);

                Label orderTitle = new Label("Order #" + item.getId() + " - " + item.getCustomerName());
                orderTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                String summary = getItemsSummary(item);
                Label items = new Label(summary);
                items.getStyleClass().add("subtitle");

                Label restaurantLabel = new Label("🏪 Restaurant: " + item.getRestaurantName());
                restaurantLabel.getStyleClass().add("subtitle");

                details.getChildren().addAll(orderTitle, items, restaurantLabel);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                VBox stats = new VBox(5);
                stats.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
                Label price = new Label("Rs. " + String.format("%.2f", item.getGrandTotal()));
                price.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                OrderStatus status = item.getStatus();
                Label statusLabel = new Label(status.name());
                
                String statusColor = "#ff9800";
                if (status == OrderStatus.DELIVERED) statusColor = "#4caf50";
                else if (status == OrderStatus.CANCELLED) statusColor = "#f44336";
                statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold; -fx-font-size: 11px;");

                stats.getChildren().addAll(price, statusLabel);

                HBox actions = new HBox(10);
                actions.setAlignment(javafx.geometry.Pos.CENTER);

                if (status == OrderStatus.PLACED) {
                    Button acceptBtn = new Button("Accept");
                    acceptBtn.getStyleClass().add("button");
                    acceptBtn.setOnAction(event -> {
                        orderService.updateOrderStatus(item.getId(), OrderStatus.ACCEPTED);
                        // Trigger Simulation manually
                        service.SimulationEngine.startSimulation(item);
                        refreshDashboard();
                    });

                    Button rejectBtn = new Button("Cancel");
                    rejectBtn.getStyleClass().add("button-secondary");
                    rejectBtn.setOnAction(event -> {
                        orderService.updateOrderStatus(item.getId(), OrderStatus.CANCELLED);
                        refreshDashboard();
                    });

                    actions.getChildren().addAll(acceptBtn, rejectBtn);
                } else if (status == OrderStatus.ACCEPTED || status == OrderStatus.PREPARING || status == OrderStatus.PACKED) {
                    // Manual status progress override
                    Button progressBtn = new Button("Next Status");
                    progressBtn.getStyleClass().add("button");
                    progressBtn.setOnAction(event -> {
                        OrderStatus next = status == OrderStatus.ACCEPTED ? OrderStatus.PREPARING : 
                                            (status == OrderStatus.PREPARING ? OrderStatus.PACKED : OrderStatus.OUT_FOR_DELIVERY);
                        orderService.updateOrderStatus(item.getId(), next);
                        refreshDashboard();
                    });
                    actions.getChildren().add(progressBtn);
                }

                card.getChildren().addAll(details, filler, stats, actions);
                setGraphic(card);
            }
        });

        refreshDashboard();
    }

    private void refreshDashboard() {
        if (ownedRestaurants == null || ownedRestaurants.isEmpty()) return;

        List<Order> ownerOrders = new ArrayList<>();
        double totalRev = 0.0;
        int completedSales = 0;

        for (Restaurant r : ownedRestaurants) {
            List<Order> list = orderService.getRestaurantOrders(r.getId());
            for (Order o : list) {
                ownerOrders.add(o);
                if (o.getStatus() == OrderStatus.DELIVERED) {
                    totalRev += o.getGrandTotal();
                    completedSales++;
                }
            }
        }

        ordersListView.getItems().setAll(ownerOrders);
        revenueLabel.setText("Rs. " + String.format("%.2f", totalRev));
        salesCountLabel.setText(String.valueOf(completedSales));
    }

    private String getItemsSummary(Order order) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < order.getItems().size(); i++) {
            OrderItem item = order.getItems().get(i);
            sb.append(item.getQuantity()).append("x ").append(item.getItemName());
            if (i < order.getItems().size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
