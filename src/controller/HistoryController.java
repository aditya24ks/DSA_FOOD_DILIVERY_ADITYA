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
import model.Customer;
import model.Order;
import model.OrderItem;
import model.MenuItem;
import service.AuthenticationService;
import service.CartService;
import service.MenuService;
import service.OrderService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Customer's order history panel.
 */
public class HistoryController implements Initializable {

    @FXML private ListView<Order> ordersListView;

    private final OrderService orderService = new OrderService();
    private final CartService cartService = new CartService();
    private final MenuService menuService = new MenuService();
    private Customer activeCustomer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof Customer) {
            activeCustomer = (Customer) user;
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
                details.setPrefWidth(440);

                Label restaurantName = new Label(item.getRestaurantName());
                restaurantName.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

                String itemsSummary = getItemsSummary(item);
                Label itemsLabel = new Label(itemsSummary);
                itemsLabel.getStyleClass().add("subtitle");
                itemsLabel.setWrapText(true);

                String dateStr = item.getOrderTime() != null ? item.getOrderTime().toString().replace("T", " ").substring(0, 16) : "";
                Label timeLabel = new Label("📅 " + dateStr);
                timeLabel.getStyleClass().add("subtitle");

                details.getChildren().addAll(restaurantName, itemsLabel, timeLabel);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                VBox actionBox = new VBox(8);
                actionBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

                Label price = new Label("Rs. " + String.format("%.2f", item.getGrandTotal()));
                price.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: white;");

                // Status Badge Color coding
                OrderStatus status = item.getStatus();
                Label statusLabel = new Label(status.name());
                String statusColor = "#b3b3b3";
                if (status == OrderStatus.DELIVERED) statusColor = "#4caf50";
                else if (status == OrderStatus.CANCELLED) statusColor = "#f44336";
                else if (status == OrderStatus.OUT_FOR_DELIVERY || status == OrderStatus.PREPARING || status == OrderStatus.ACCEPTED || status == OrderStatus.PLACED) {
                    statusColor = "#ff9800";
                }
                statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold; -fx-font-size: 11px;");

                actionBox.getChildren().addAll(price, statusLabel);

                // Add conditional Track or Reorder Buttons
                Button actionBtn = new Button();
                if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
                    actionBtn.setText("Re-order");
                    actionBtn.getStyleClass().add("button-secondary");
                    actionBtn.setOnAction(event -> {
                        copyOrderItemsToCart(item);
                        NavigationUtils.navigateTo("/resources/fxml/cart.fxml");
                    });
                } else {
                    actionBtn.setText("Track Live");
                    actionBtn.getStyleClass().add("button");
                    actionBtn.setOnAction(event -> {
                        OrderTrackingController ctrl = NavigationUtils.navigateAndGetController("/resources/fxml/order_tracking.fxml");
                        if (ctrl != null) {
                            ctrl.loadOrder(item);
                        }
                    });
                }

                card.getChildren().addAll(details, filler, actionBox, actionBtn);
                setGraphic(card);
            }
        });

        loadOrderHistory();
    }

    private void loadOrderHistory() {
        if (activeCustomer == null) return;
        ordersListView.getItems().setAll(orderService.getCustomerOrders(activeCustomer.getId()));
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

    private void copyOrderItemsToCart(Order order) {
        if (activeCustomer == null) return;
        cartService.clearCart(activeCustomer);
        for (OrderItem item : order.getItems()) {
            MenuItem mi = menuService.getMenuItemById(item.getMenuItemId());
            if (mi != null) {
                cartService.addItemToCart(activeCustomer, mi, item.getQuantity());
            }
        }
    }
}
