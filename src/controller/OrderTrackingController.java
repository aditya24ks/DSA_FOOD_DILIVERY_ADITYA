package controller;

import enums.OrderStatus;
import enums.DeliveryStatus;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import model.Delivery;
import model.Order;
import model.Person;
import service.AuthenticationService;
import service.DeliveryService;
import service.NotificationService;
import service.OrderService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Live Order Tracking screen.
 */
public class OrderTrackingController implements Initializable {

    @FXML private Label orderIdLabel;

    // Progress milestone dots
    @FXML private Label placedDot;
    @FXML private Label acceptedDot;
    @FXML private Label preparingDot;
    @FXML private Label packedDot;
    @FXML private Label outDot;
    @FXML private Label deliveredDot;

    // Delivery rider info
    @FXML private VBox partnerInfoBox;
    @FXML private Label partnerNameLabel;
    @FXML private Label partnerPhoneLabel;
    @FXML private Label partnerCoordinatesLabel;

    @FXML private ListView<String> trackingLogsList;
    @FXML private Button refreshBtn;
    @FXML private Button backHomeBtn;

    private Order activeOrder;
    private final OrderService orderService = new OrderService();
    private final DeliveryService deliveryService = new DeliveryService();
    private final NotificationService notificationService = new NotificationService();

    private boolean isSubscribed = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        partnerInfoBox.managedProperty().bind(partnerInfoBox.visibleProperty());
    }

    /**
     * Loads the order data and initializes updates.
     */
    public void loadOrder(Order order) {
        this.activeOrder = order;
        if (order == null) return;

        orderIdLabel.setText("Order ID: #" + order.getId());
        refreshStatusDisplay();

        // Subscribe to Observer notifications to enable live UI updates
        if (!isSubscribed) {
            Person user = AuthenticationService.getCurrentUser();
            if (user != null) {
                notificationService.subscribe(user, notification -> {
                    if (notification.getMessage().contains("#" + activeOrder.getId()) || 
                        notification.getMessage().toLowerCase().contains("order ID: " + activeOrder.getId()) ||
                        notification.getMessage().toLowerCase().contains("order id #" + activeOrder.getId())) {
                        
                        Platform.runLater(() -> {
                            // Re-fetch order from database/mock repo to get latest status
                            Order updated = orderService.getOrderById(activeOrder.getId());
                            if (updated != null) {
                                activeOrder = updated;
                                refreshStatusDisplay();
                                trackingLogsList.getItems().add(0, "[" + java.time.LocalTime.now().toString().substring(0, 8) + "] " + notification.getTitle() + ": " + notification.getMessage());
                            }
                        });
                    }
                });
                isSubscribed = true;
            }
        }
    }

    private void refreshStatusDisplay() {
        if (activeOrder == null) return;

        OrderStatus status = activeOrder.getStatus();
        
        // Reset all dots to gray default
        String grayStyle = "-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-padding: 10px 15px; -fx-background-radius: 50%; -fx-font-weight: bold;";
        String redStyle = "-fx-background-color: #e23744; -fx-text-fill: white; -fx-padding: 10px 15px; -fx-background-radius: 50%; -fx-font-weight: bold;";
        String greenStyle = "-fx-background-color: #4caf50; -fx-text-fill: white; -fx-padding: 10px 15px; -fx-background-radius: 50%; -fx-font-weight: bold;";

        placedDot.setStyle(grayStyle);
        acceptedDot.setStyle(grayStyle);
        preparingDot.setStyle(grayStyle);
        packedDot.setStyle(grayStyle);
        outDot.setStyle(grayStyle);
        deliveredDot.setStyle(grayStyle);

        // Highlight milestones
        switch (status) {
            case DELIVERED:
                deliveredDot.setStyle(greenStyle);
            case OUT_FOR_DELIVERY:
                outDot.setStyle(status == OrderStatus.OUT_FOR_DELIVERY ? redStyle : greenStyle);
            case PACKED:
                packedDot.setStyle(status == OrderStatus.PACKED ? redStyle : greenStyle);
            case PREPARING:
                preparingDot.setStyle(status == OrderStatus.PREPARING ? redStyle : greenStyle);
            case ACCEPTED:
                acceptedDot.setStyle(status == OrderStatus.ACCEPTED ? redStyle : greenStyle);
            case PLACED:
                placedDot.setStyle(status == OrderStatus.PLACED ? redStyle : greenStyle);
                break;
            case CANCELLED:
                placedDot.setStyle("-fx-background-color: #757575; -fx-text-fill: white; -fx-padding: 10px 15px; -fx-background-radius: 50%;");
                break;
        }

        // Fetch driver tracking details
        Delivery delivery = deliveryService.getDeliveryByOrder(activeOrder.getId());
        if (delivery != null) {
            partnerInfoBox.setVisible(true);
            partnerNameLabel.setText("👤 " + delivery.getDeliveryPartnerName());
            partnerPhoneLabel.setText("📞 " + delivery.getDeliveryPartnerPhone());
            partnerCoordinatesLabel.setText("🗺️ Coordinates: " + String.format("%.4f", delivery.getCurrentLatitude()) + ", " + String.format("%.4f", delivery.getCurrentLongitude()));
        } else {
            partnerInfoBox.setVisible(false);
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        if (activeOrder == null) return;
        Order updated = orderService.getOrderById(activeOrder.getId());
        if (updated != null) {
            activeOrder = updated;
            refreshStatusDisplay();
            trackingLogsList.getItems().add(0, "[LOG] Manual Status Refresh Executed. Current state: " + activeOrder.getStatus());
        }
    }

    @FXML
    private void handleBackHome(ActionEvent event) {
        // Unsubscribe observer on exit to prevent leaks
        if (isSubscribed) {
            Person user = AuthenticationService.getCurrentUser();
            if (user != null) {
                notificationService.unsubscribe(user);
            }
        }
        NavigationUtils.navigateTo("/resources/fxml/home.fxml");
    }
}
