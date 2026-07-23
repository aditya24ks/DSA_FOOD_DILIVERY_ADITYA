package controller;

import enums.FoodCategory;
import exceptions.InvalidCouponException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.*;
import service.AuthenticationService;
import service.CartService;
import service.CouponService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Customer's active cart.
 */
public class CartController implements Initializable {

    @FXML private ListView<CartItem> cartListView;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label deliveryFeeLabel;
    @FXML private HBox discountRow;
    @FXML private Label discountLabel;
    @FXML private Label grandTotalLabel;
    @FXML private TextField couponField;
    @FXML private Label couponStatusLabel;
    @FXML private ComboBox<Address> addressComboBox;
    @FXML private Label errorLabel;

    private final CartService cartService = new CartService();
    private final CouponService couponService = new CouponService();
    
    private Customer activeCustomer;
    private Cart activeCart;
    private Coupon appliedCoupon;
    private double discountAmount = 0.0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof Customer) {
            activeCustomer = (Customer) user;
            activeCart = activeCustomer.getCart();
        }

        // Configure Custom ListCell for Cart Items
        cartListView.setCellFactory(param -> new ListCell<CartItem>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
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

                Label name = new Label(item.getItem().getName());
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                Label price = new Label("Rs. " + (item.getItem().getPrice() * item.getQuantity()));
                price.setStyle("-fx-text-fill: #e23744; -fx-font-weight: bold;");

                VBox details = new VBox(3);
                details.getChildren().addAll(name, price);

                HBox filler = new HBox();
                HBox.setHgrow(filler, javafx.scene.layout.Priority.ALWAYS);

                // Quantity adjusters
                HBox adjusters = new HBox(8);
                adjusters.setAlignment(javafx.geometry.Pos.CENTER);

                Button decBtn = new Button("-");
                decBtn.getStyleClass().add("button-secondary");
                decBtn.setPrefWidth(25);
                decBtn.setOnAction(event -> {
                    cartService.updateCartItemQuantity(activeCustomer, item.getItem(), item.getQuantity() - 1);
                    refreshCartView();
                });

                Label qtyLabel = new Label(String.valueOf(item.getQuantity()));
                qtyLabel.setStyle("-fx-font-weight: bold;");

                Button incBtn = new Button("+");
                incBtn.getStyleClass().add("button-secondary");
                incBtn.setPrefWidth(25);
                incBtn.setOnAction(event -> {
                    cartService.updateCartItemQuantity(activeCustomer, item.getItem(), item.getQuantity() + 1);
                    refreshCartView();
                });

                adjusters.getChildren().addAll(decBtn, qtyLabel, incBtn);
                card.getChildren().addAll(details, filler, adjusters);
                setGraphic(card);
            }
        });

        // Configure Address Choices
        if (activeCustomer != null) {
            // If customer has no address records, register a mock default address automatically
            if (activeCustomer.getAddresses().isEmpty()) {
                activeCustomer.addAddress(new Address(1, activeCustomer.getId(), "A-12, Sector 62", "Noida", "201301", "Home"));
                activeCustomer.addAddress(new Address(2, activeCustomer.getId(), "Building 10, DLF Cyber City", "Gurugram", "122002", "Work"));
            }
            addressComboBox.getItems().setAll(activeCustomer.getAddresses());
            if (!activeCustomer.getAddresses().isEmpty()) {
                addressComboBox.setValue(activeCustomer.getAddresses().get(0)); // Default selection
            }
        }

        refreshCartView();
    }

    private void refreshCartView() {
        if (activeCart != null) {
            cartListView.getItems().setAll(activeCart.getItems());
            
            double sub = activeCart.getSubtotal();
            double tax = activeCart.getTax();
            double delivery = activeCart.getDeliveryFee();
            
            subtotalLabel.setText("Rs. " + String.format("%.2f", sub));
            taxLabel.setText("Rs. " + String.format("%.2f", tax));
            deliveryFeeLabel.setText("Rs. " + String.format("%.2f", delivery));

            // Reevaluate discount if coupon was applied
            if (appliedCoupon != null) {
                try {
                    couponService.validateCoupon(appliedCoupon.getCode(), sub);
                    discountAmount = couponService.calculateDiscount(sub, appliedCoupon);
                    discountRow.setVisible(true);
                    discountLabel.setText("-Rs. " + String.format("%.2f", discountAmount));
                } catch (InvalidCouponException e) {
                    // Coupon no longer valid (e.g. subtotal dropped below threshold)
                    appliedCoupon = null;
                    discountAmount = 0.0;
                    discountRow.setVisible(false);
                    couponStatusLabel.setText(e.getMessage());
                }
            } else {
                discountAmount = 0.0;
                discountRow.setVisible(false);
            }

            double grand = sub + tax + delivery - discountAmount;
            if (grand < 0) grand = 0.0;
            grandTotalLabel.setText("Rs. " + String.format("%.2f", grand));
        }
    }

    @FXML
    private void handleApplyCoupon(ActionEvent event) {
        String code = couponField.getText();
        if (code == null || code.trim().isEmpty()) {
            couponStatusLabel.setText("Please enter code.");
            return;
        }

        try {
            double sub = activeCart.getSubtotal();
            couponService.validateCoupon(code, sub);
            
            Coupon coupon = couponService.getCouponByCode(code);
            appliedCoupon = coupon;
            couponStatusLabel.setText("Coupon applied successfully!");
            couponStatusLabel.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 11px;");
            
            refreshCartView();
        } catch (InvalidCouponException e) {
            couponStatusLabel.setText(e.getMessage());
            couponStatusLabel.setStyle("-fx-text-fill: #e23744; -fx-font-size: 11px;");
            appliedCoupon = null;
            refreshCartView();
        }
    }

    @FXML
    private void handleCheckout(ActionEvent event) {
        if (activeCart == null || activeCart.getItems().isEmpty()) {
            errorLabel.setText("Cart is empty.");
            return;
        }

        Address address = addressComboBox.getValue();
        if (address == null) {
            errorLabel.setText("Please select a delivery address.");
            return;
        }

        errorLabel.setText("");
        
        // Navigate and pass properties to the PaymentController
        PaymentController ctrl = NavigationUtils.navigateAndGetController("/resources/fxml/payment.fxml");
        if (ctrl != null) {
            ctrl.setupPayment(activeCart, appliedCoupon, address);
        }
    }
}
