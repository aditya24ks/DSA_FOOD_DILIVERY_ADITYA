package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Customer;
import model.Transaction;
import model.Wallet;
import service.AuthenticationService;
import service.NotificationService;
import service.WalletService;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Customer's wallet view.
 */
public class WalletController implements Initializable {

    @FXML private Label balanceLabel;
    @FXML private TextField amountField;
    @FXML private Button topUpBtn;
    @FXML private Label statusLabel;
    @FXML private ListView<Transaction> transactionsListView;

    private final WalletService walletService = new WalletService();
    private final NotificationService notificationService = new NotificationService();
    private Customer activeCustomer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof Customer) {
            activeCustomer = (Customer) user;
        }

        // Configure Custom Transaction Cell rendering
        transactionsListView.setCellFactory(param -> new ListCell<Transaction>() {
            @Override
            protected void updateItem(Transaction item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                card.setPrefHeight(50);

                boolean isCredit = item.getType().equalsIgnoreCase("CREDIT");
                Label typeBadge = new Label(isCredit ? "＋ CREDIT" : "－ DEBIT");
                typeBadge.setStyle("-fx-background-color: " + (isCredit ? "rgba(76, 175, 80, 0.15)" : "rgba(226, 55, 68, 0.15)") + 
                                   "; -fx-text-fill: " + (isCredit ? "#4caf50" : "#e23744") + 
                                   "; -fx-padding: 3px 8px; -fx-font-weight: bold; -fx-background-radius: 4px;");

                VBox details = new VBox(3);
                Label desc = new Label(item.getDescription());
                desc.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                
                String timeStr = item.getTimestamp() != null ? item.getTimestamp().toString().replace("T", " ").substring(0, 19) : "";
                Label timestamp = new Label(timeStr);
                timestamp.getStyleClass().add("subtitle");
                details.getChildren().addAll(desc, timestamp);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                Label amount = new Label((isCredit ? "+" : "-") + " Rs. " + item.getAmount());
                amount.setStyle("-fx-text-fill: " + (isCredit ? "#4caf50" : "#e23744") + "; -fx-font-weight: bold; -fx-font-size: 14px;");

                card.getChildren().addAll(typeBadge, details, filler, amount);
                setGraphic(card);
            }
        });

        refreshWalletView();
    }

    private void refreshWalletView() {
        if (activeCustomer == null) return;
        Wallet w = walletService.getWalletByCustomer(activeCustomer.getId());
        if (w != null) {
            balanceLabel.setText("Rs. " + String.format("%.2f", w.getBalance()));
            transactionsListView.getItems().setAll(w.getTransactions());
        }
    }

    @FXML
    private void handleTopUp(ActionEvent event) {
        String input = amountField.getText();
        if (input == null || input.trim().isEmpty()) {
            statusLabel.setText("Please enter a valid amount.");
            statusLabel.setStyle("-fx-text-fill: #e23744;");
            return;
        }

        try {
            double amt = Double.parseDouble(input);
            if (amt <= 0) {
                statusLabel.setText("Amount must be greater than zero.");
                statusLabel.setStyle("-fx-text-fill: #e23744;");
                return;
            }

            boolean success = walletService.creditBalance(activeCustomer.getId(), amt, "Wallet Recharge (Self Top-up)");
            if (success) {
                statusLabel.setText("Successfully added Rs. " + amt + " to your wallet!");
                statusLabel.setStyle("-fx-text-fill: #4caf50;");
                amountField.clear();
                
                // Dispatch notification to trigger Observer updates (e.g. topbar refresh)
                notificationService.sendNotification(activeCustomer, "Wallet Credited", "Top-up of Rs. " + amt + " completed successfully.", enums.NotificationType.TRANSACTION);
                
                refreshWalletView();
            } else {
                statusLabel.setText("Failed to recharge wallet.");
                statusLabel.setStyle("-fx-text-fill: #e23744;");
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid number format.");
            statusLabel.setStyle("-fx-text-fill: #e23744;");
        }
    }
}
