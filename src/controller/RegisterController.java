package controller;

import enums.UserRole;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.*;
import service.AuthenticationService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the registration screen.
 */
public class RegisterController implements Initializable {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<UserRole> roleComboBox;
    @FXML private VBox riderDetailsBox;
    @FXML private TextField vehicleField;
    @FXML private Label errorLabel;

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.getItems().setAll(UserRole.values());
        roleComboBox.setValue(UserRole.CUSTOMER);
        
        // Dynamic layout management for rider details
        riderDetailsBox.visibleProperty().bind(roleComboBox.valueProperty().isEqualTo(UserRole.DELIVERY_PARTNER));
        riderDetailsBox.managedProperty().bind(riderDetailsBox.visibleProperty());
    }

    @FXML
    private void handleRoleChanged(ActionEvent event) {
        // Handled automatically via JavaFX bindings in initialize()
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String password = passwordField.getText();
        UserRole role = roleComboBox.getValue();

        if (name == null || name.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty() ||
            password == null || password.isEmpty()) {
            errorLabel.setText("Please fill in all details.");
            return;
        }

        Person p;
        try {
            switch (role) {
                case CUSTOMER:
                    p = new Customer(0, name, email, phone, password);
                    break;
                case RESTAURANT_OWNER:
                    p = new RestaurantOwner(0, name, email, phone, password);
                    break;
                case DELIVERY_PARTNER:
                    String veh = vehicleField.getText();
                    if (veh == null || veh.trim().isEmpty()) {
                        errorLabel.setText("Vehicle number is required for Delivery Partners.");
                        return;
                    }
                    p = new DeliveryPartner(0, name, email, phone, password, veh.trim());
                    break;
                case ADMIN:
                    p = new Admin(0, name, email, phone, password);
                    break;
                default:
                    errorLabel.setText("Invalid user role selected.");
                    return;
            }
            
            boolean registered = authService.register(p);
            if (registered) {
                errorLabel.setText("");
                System.out.println("User registered: " + p.getName() + " (" + p.getRole() + ")");
                NavigationUtils.navigateTo("/resources/fxml/login.fxml");
            } else {
                errorLabel.setText("Registration failed. Email might already be taken.");
            }
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleGoToLogin(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/login.fxml");
    }
}
