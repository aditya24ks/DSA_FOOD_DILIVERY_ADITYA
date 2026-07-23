package controller;

import enums.PaymentMethod;
import exceptions.PaymentFailedException;
import exceptions.WalletBalanceLowException;
import interfaces.PaymentStrategy;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.*;
import service.*;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Payment and Checkout completion.
 */
public class PaymentController implements Initializable {

    @FXML private RadioButton walletRadio;
    @FXML private RadioButton cardRadio;
    @FXML private RadioButton upiRadio;
    @FXML private RadioButton cashRadio;
    @FXML private ToggleGroup paymentMethodsGroup;
    @FXML private Label amountLabel;

    // View panels
    @FXML private VBox walletBox;
    @FXML private Label walletBalanceLabel;
    @FXML private Label walletWarningLabel;
    @FXML private VBox cardBox;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private TextField cvvField;
    @FXML private VBox upiBox;
    @FXML private TextField upiField;
    @FXML private VBox cashBox;
    @FXML private Label paymentErrorLabel;
    @FXML private Button payBtn;

    private Cart activeCart;
    private Coupon appliedCoupon;
    private Address selectedAddress;
    
    private Customer activeCustomer;
    private final WalletService walletService = new WalletService();
    private final OrderService orderService = new OrderService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        model.Person user = AuthenticationService.getCurrentUser();
        if (user instanceof Customer) {
            activeCustomer = (Customer) user;
        }

        // Configure dynamic layout bindings
        walletBox.managedProperty().bind(walletBox.visibleProperty());
        cardBox.managedProperty().bind(cardBox.visibleProperty());
        upiBox.managedProperty().bind(upiBox.visibleProperty());
        cashBox.managedProperty().bind(cashBox.visibleProperty());
    }

    /**
     * Sets checkout parameters.
     */
    public void setupPayment(Cart cart, Coupon coupon, Address address) {
        this.activeCart = cart;
        this.appliedCoupon = coupon;
        this.selectedAddress = address;

        double grandTotal = calculateGrandTotal();
        amountLabel.setText("Rs. " + String.format("%.2f", grandTotal));

        // Setup Wallet balance details
        if (activeCustomer != null) {
            Wallet w = walletService.getWalletByCustomer(activeCustomer.getId());
            if (w != null) {
                walletBalanceLabel.setText("Rs. " + String.format("%.2f", w.getBalance()));
                if (w.getBalance() < grandTotal) {
                    walletWarningLabel.setText("Insufficient wallet balance. Please choose another method or top up.");
                    walletRadio.setDisable(true);
                    cardRadio.setSelected(true); // Switch default
                    showCardInput();
                } else {
                    walletWarningLabel.setText("");
                    walletRadio.setDisable(false);
                    walletRadio.setSelected(true);
                    showWalletInput();
                }
            }
        }
    }

    private double calculateGrandTotal() {
        if (activeCart == null) return 0.0;
        double sub = activeCart.getSubtotal();
        double discount = 0.0;
        if (appliedCoupon != null) {
            discount = new CouponService().calculateDiscount(sub, appliedCoupon);
        }
        double grand = sub + activeCart.getTax() + activeCart.getDeliveryFee() - discount;
        return grand < 0 ? 0.0 : grand;
    }

    @FXML
    private void handleMethodSelect(ActionEvent event) {
        if (walletRadio.isSelected()) showWalletInput();
        else if (cardRadio.isSelected()) showCardInput();
        else if (upiRadio.isSelected()) showUpiInput();
        else if (cashRadio.isSelected()) showCashInput();
    }

    private void showWalletInput() {
        walletBox.setVisible(true);
        cardBox.setVisible(false);
        upiBox.setVisible(false);
        cashBox.setVisible(false);
    }

    private void showCardInput() {
        walletBox.setVisible(false);
        cardBox.setVisible(true);
        upiBox.setVisible(false);
        cashBox.setVisible(false);
    }

    private void showUpiInput() {
        walletBox.setVisible(false);
        cardBox.setVisible(false);
        upiBox.setVisible(true);
        cashBox.setVisible(false);
    }

    private void showCashInput() {
        walletBox.setVisible(false);
        cardBox.setVisible(false);
        upiBox.setVisible(false);
        cashBox.setVisible(true);
    }

    @FXML
    private void handleProcessPayment(ActionEvent event) {
        if (activeCustomer == null || activeCart == null || selectedAddress == null) {
            paymentErrorLabel.setText("Session state missing. Checkout failed.");
            return;
        }

        double grandTotal = calculateGrandTotal();
        PaymentMethod method = PaymentMethod.WALLET;
        PaymentStrategy strategy = null;

        if (walletRadio.isSelected()) {
            method = PaymentMethod.WALLET;
            strategy = new WalletPaymentStrategy(activeCustomer.getId(), walletService);
        } else if (cardRadio.isSelected()) {
            method = PaymentMethod.CARD;
            String cardNum = cardNumberField.getText();
            String exp = expiryField.getText();
            String cvv = cvvField.getText();
            strategy = new CardPaymentStrategy(cardNum, exp, cvv);
        } else if (upiRadio.isSelected()) {
            method = PaymentMethod.UPI;
            String upi = upiField.getText();
            strategy = new UpiPaymentStrategy(upi);
        } else if (cashRadio.isSelected()) {
            method = PaymentMethod.CASH;
            strategy = new CashPaymentStrategy();
        }

        try {
            paymentErrorLabel.setText("");
            Order placedOrder = orderService.placeOrder(
                activeCustomer, 
                activeCart, 
                appliedCoupon, 
                method, 
                strategy, 
                selectedAddress.getId(), 
                selectedAddress.toString()
            );

            if (placedOrder != null) {
                // Navigate directly to tracking view passing order details
                OrderTrackingController ctrl = NavigationUtils.navigateAndGetController("/resources/fxml/order_tracking.fxml");
                if (ctrl != null) {
                    ctrl.loadOrder(placedOrder);
                }
            }
        } catch (PaymentFailedException e) {
            paymentErrorLabel.setText("Payment Execution Failed: " + e.getMessage());
        } catch (Exception e) {
            paymentErrorLabel.setText("Failed to place order: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
