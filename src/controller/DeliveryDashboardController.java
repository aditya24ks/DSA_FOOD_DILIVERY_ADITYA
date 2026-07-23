package controller;

import enums.DeliveryStatus;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Delivery;
import model.DeliveryPartner;
import service.AuthenticationService;
import service.DeliveryService;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller class for the Delivery Partner dashboard.
 */
public class DeliveryDashboardController implements Initializable {

    @FXML private Button statusToggleBtn;
    @FXML private Label ratingLabel;
    @FXML private Label deliveriesCountLabel;
    @FXML private ListView<Delivery> tasksListView;

    private final DeliveryService deliveryService = new DeliveryService();
    private DeliveryPartner activePartner;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof DeliveryPartner) {
            activePartner = (DeliveryPartner) user;
        }

        // Configure Custom Task Cell rendering
        tasksListView.setCellFactory(param -> new ListCell<Delivery>() {
            @Override
            protected void updateItem(Delivery item, boolean empty) {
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

                VBox details = new VBox(5);
                details.setPrefWidth(420);

                Label orderLabel = new Label("Delivery Task ID: #" + item.getId() + " (Order Reference: #" + item.getOrderId() + ")");
                orderLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                Label coordinates = new Label("🗺️ Coordinates: " + String.format("%.4f", item.getCurrentLatitude()) + ", " + String.format("%.4f", item.getCurrentLongitude()));
                coordinates.getStyleClass().add("subtitle");

                details.getChildren().addAll(orderLabel, coordinates);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                VBox stats = new VBox(5);
                stats.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

                DeliveryStatus status = item.getStatus();
                Label statusLabel = new Label(status.name());
                String statusColor = "#ff9800";
                if (status == DeliveryStatus.DELIVERED) statusColor = "#4caf50";
                statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold; -fx-font-size: 11px;");
                stats.getChildren().add(statusLabel);

                HBox actions = new HBox(10);
                actions.setAlignment(javafx.geometry.Pos.CENTER);

                if (status == DeliveryStatus.ASSIGNED) {
                    Button pickBtn = new Button("Pick Up Order");
                    pickBtn.getStyleClass().add("button");
                    pickBtn.setOnAction(event -> {
                        deliveryService.updateStatus(item.getId(), DeliveryStatus.PICKED_UP);
                        // Also sync order status to OUT_FOR_DELIVERY
                        new service.OrderService().updateOrderStatus(item.getOrderId(), enums.OrderStatus.OUT_FOR_DELIVERY);
                        refreshDashboard();
                    });
                    actions.getChildren().add(pickBtn);
                } else if (status == DeliveryStatus.PICKED_UP) {
                    Button deliverBtn = new Button("Complete Delivery");
                    deliverBtn.getStyleClass().add("button");
                    deliverBtn.setStyle("-fx-background-color: #4caf50;");
                    deliverBtn.setOnAction(event -> {
                        deliveryService.updateStatus(item.getId(), DeliveryStatus.DELIVERED);
                        // Sync order status to DELIVERED
                        new service.OrderService().updateOrderStatus(item.getOrderId(), enums.OrderStatus.DELIVERED);
                        // Release rider
                        deliveryService.updatePartnerStatus(activePartner.getId(), true);
                        refreshDashboard();
                    });
                    actions.getChildren().add(deliverBtn);
                }

                card.getChildren().addAll(details, filler, stats, actions);
                setGraphic(card);
            }
        });

        refreshDashboard();
    }

    private void refreshDashboard() {
        if (activePartner == null) return;

        // Sync local object properties
        DeliveryPartner updatedPartner = deliveryService.getPartner(activePartner.getId());
        if (updatedPartner != null) {
            activePartner = updatedPartner;
        }

        ratingLabel.setText("★ " + String.format("%.1f", activePartner.getRating()));

        // Toggle Status Button formatting
        if (activePartner.isOnline()) {
            statusToggleBtn.setText("Go Offline (Busy)");
            statusToggleBtn.setStyle("-fx-background-color: #e23744; -fx-text-fill: white; -fx-font-weight: bold;");
        } else {
            statusToggleBtn.setText("Go Online (Available)");
            statusToggleBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-font-weight: bold;");
        }

        // Load tasks history lists
        List<Delivery> tasks = deliveryService.getPartnerHistory(activePartner.getId());
        tasksListView.getItems().setAll(tasks);

        long completed = tasks.stream().filter(d -> d.getStatus() == DeliveryStatus.DELIVERED).count();
        deliveriesCountLabel.setText(String.valueOf(completed));
    }

    @FXML
    private void handleToggleStatus(ActionEvent event) {
        if (activePartner == null) return;
        boolean nextState = !activePartner.isOnline();
        deliveryService.updatePartnerStatus(activePartner.getId(), nextState);
        refreshDashboard();
    }
}
