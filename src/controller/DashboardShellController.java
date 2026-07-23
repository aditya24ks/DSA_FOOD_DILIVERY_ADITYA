package controller;

import enums.UserRole;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import model.Person;
import model.Customer;
import model.Wallet;
import service.AuthenticationService;
import service.NotificationService;
import service.WalletService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shell controller aggregating navigation drawer and top bar widgets.
 */
public class DashboardShellController implements Initializable {

    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label topWalletLabel;
    @FXML private Button notificationBell;
    @FXML private StackPane innerContentArea;

    // Sidebar navigation buttons
    @FXML private Button homeBtn;
    @FXML private Button cartBtn;
    @FXML private Button favoritesBtn;
    @FXML private Button historyBtn;
    @FXML private Button walletBtn;
    @FXML private Button profileBtn;
    @FXML private Button ownerDashboardBtn;
    @FXML private Button adminDashboardBtn;
    @FXML private Button deliveryDashboardBtn;

    private Person sessionUser;
    private final NotificationService notificationService = new NotificationService();
    private final WalletService walletService = new WalletService();
    private final AtomicInteger unreadNotifications = new AtomicInteger(0);

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Direct Navigation utility to swap views inside our inner container
        NavigationUtils.setMainContainer(innerContentArea);

        // Bind visibility to managed state for clean CSS flow
        ownerDashboardBtn.managedProperty().bind(ownerDashboardBtn.visibleProperty());
        adminDashboardBtn.managedProperty().bind(adminDashboardBtn.visibleProperty());
        deliveryDashboardBtn.managedProperty().bind(deliveryDashboardBtn.visibleProperty());
        
        homeBtn.managedProperty().bind(homeBtn.visibleProperty());
        cartBtn.managedProperty().bind(cartBtn.visibleProperty());
        favoritesBtn.managedProperty().bind(favoritesBtn.visibleProperty());
        historyBtn.managedProperty().bind(historyBtn.visibleProperty());
        walletBtn.managedProperty().bind(walletBtn.visibleProperty());
        
        updateWalletDisplay();
    }

    /**
     * Initializes the view elements based on the authenticated Person session.
     */
    public void setupRoleView(Person user) {
        this.sessionUser = user;
        if (user == null) return;

        userNameLabel.setText(user.getName());
        userRoleLabel.setText(user.getRole().name());

        // Configure role permissions and entry page
        switch (user.getRole()) {
            case CUSTOMER:
                homeBtn.setVisible(true);
                cartBtn.setVisible(true);
                favoritesBtn.setVisible(true);
                historyBtn.setVisible(true);
                walletBtn.setVisible(true);
                
                NavigationUtils.navigateTo("/resources/fxml/home.fxml");
                break;
                
            case RESTAURANT_OWNER:
                // Hide customer widgets
                homeBtn.setVisible(false);
                cartBtn.setVisible(false);
                favoritesBtn.setVisible(false);
                historyBtn.setVisible(false);
                walletBtn.setVisible(false);
                
                ownerDashboardBtn.setVisible(true);
                NavigationUtils.navigateTo("/resources/fxml/owner_dashboard.fxml");
                break;
                
            case DELIVERY_PARTNER:
                homeBtn.setVisible(false);
                cartBtn.setVisible(false);
                favoritesBtn.setVisible(false);
                historyBtn.setVisible(false);
                walletBtn.setVisible(false);
                
                deliveryDashboardBtn.setVisible(true);
                NavigationUtils.navigateTo("/resources/fxml/delivery_dashboard.fxml");
                break;
                
            case ADMIN:
                homeBtn.setVisible(false);
                cartBtn.setVisible(false);
                favoritesBtn.setVisible(false);
                historyBtn.setVisible(false);
                walletBtn.setVisible(false);
                
                adminDashboardBtn.setVisible(true);
                NavigationUtils.navigateTo("/resources/fxml/admin_dashboard.fxml");
                break;
        }

        updateWalletDisplay();

        // Subscribe to Observer notifications dispatch
        notificationService.subscribe(user, notification -> {
            Platform.runLater(() -> {
                int count = unreadNotifications.incrementAndGet();
                notificationBell.setText("🔔 (" + count + ")");
                
                // Print notification dynamically on screen console/alert
                System.out.println("ALERT DISPATCHED: " + notification.getTitle() + " - " + notification.getMessage());
                
                // Automatically refresh wallet view if transaction alerts occur
                if (notification.getType() == enums.NotificationType.TRANSACTION) {
                    updateWalletDisplay();
                }
            });
        });
    }

    /**
     * Triggers wallet balances refresh.
     */
    public void updateWalletDisplay() {
        if (sessionUser instanceof Customer) {
            Wallet w = walletService.getWalletByCustomer(sessionUser.getId());
            if (w != null) {
                topWalletLabel.setText("Rs. " + String.format("%.2f", w.getBalance()));
            }
        } else {
            topWalletLabel.setText("N/A");
        }
    }

    @FXML
    private void showHome(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/home.fxml");
    }

    @FXML
    private void showCart(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/cart.fxml");
    }

    @FXML
    private void showFavorites(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/favorites.fxml");
    }

    @FXML
    private void showHistory(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/history.fxml");
    }

    @FXML
    private void showWallet(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/wallet.fxml");
    }

    @FXML
    private void showProfile(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/profile.fxml");
    }

    @FXML
    private void showOwnerDashboard(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/owner_dashboard.fxml");
    }

    @FXML
    private void showAdminDashboard(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/admin_dashboard.fxml");
    }

    @FXML
    private void showDeliveryDashboard(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/delivery_dashboard.fxml");
    }

    @FXML
    private void showNotifications(ActionEvent event) {
        unreadNotifications.set(0);
        notificationBell.setText("🔔 (0)");
        
        // Dynamic information prompt
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Zomato Notifications");
        alert.setHeaderText("Your Recent Updates");
        alert.setContentText("Check console logs to see historical notifications sent during order prepare simulation!");
        alert.showAndWait();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (sessionUser != null) {
            notificationService.unsubscribe(sessionUser);
            new AuthenticationService().logout(sessionUser);
        }
        
        // Restore Main application container window shell
        NavigationUtils.setMainContainer(app.Main.getRootContainer());
        NavigationUtils.navigateTo("/resources/fxml/login.fxml");
    }
}
