package controller;

import enums.UserRole;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Person;
import service.AuthenticationService;
import utils.NavigationUtils;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the Login panel.
 */
public class LoginController implements Initializable {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<UserRole> roleComboBox;
    @FXML private Label errorLabel;

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.getItems().setAll(UserRole.values());
        roleComboBox.setValue(UserRole.CUSTOMER); // Default
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();
        UserRole role = roleComboBox.getValue();

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            errorLabel.setText("Please fill in all credentials.");
            return;
        }

        Person p = authService.login(email.trim(), password, role);
        if (p != null) {
            errorLabel.setText("");
            System.out.println("Session established for: " + p.getName());
            
            // Navigate to Dashboard Shell (passes role context)
            DashboardShellController shell = NavigationUtils.navigateAndGetController("/resources/fxml/dashboard_shell.fxml");
            if (shell != null) {
                shell.setupRoleView(p);
            }
        } else {
            errorLabel.setText("Invalid email, password, or login role choice.");
        }
    }

    @FXML
    private void handleGoToRegister(ActionEvent event) {
        NavigationUtils.navigateTo("/resources/fxml/register.fxml");
    }
}
