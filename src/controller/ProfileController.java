package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Person;
import service.AuthenticationService;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller class for the user's Profile screen.
 */
public class ProfileController implements Initializable {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Label profileStatusLabel;
    @FXML private Button saveProfileBtn;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label passwordStatusLabel;
    @FXML private Button changePassBtn;

    private final AuthenticationService authService = new AuthenticationService();
    private Person activeUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        activeUser = AuthenticationService.getCurrentUser();
        if (activeUser != null) {
            nameField.setText(activeUser.getName());
            emailField.setText(activeUser.getEmail());
            phoneField.setText(activeUser.getPhone());
        }
    }

    @FXML
    private void handleSaveProfile(ActionEvent event) {
        if (activeUser == null) return;

        String name = nameField.getText();
        String phone = phoneField.getText();

        if (name == null || name.trim().isEmpty() || phone == null || phone.trim().isEmpty()) {
            profileStatusLabel.setText("Please fill in name and phone.");
            profileStatusLabel.setStyle("-fx-text-fill: #e23744;");
            return;
        }

        try {
            activeUser.setName(name.trim());
            activeUser.setPhone(phone.trim());
            
            boolean success = authService.updateProfile(activeUser);
            if (success) {
                profileStatusLabel.setText("Profile updated successfully!");
                profileStatusLabel.setStyle("-fx-text-fill: #4caf50;");
            } else {
                profileStatusLabel.setText("Failed to update profile details.");
                profileStatusLabel.setStyle("-fx-text-fill: #e23744;");
            }
        } catch (IllegalArgumentException e) {
            profileStatusLabel.setText(e.getMessage());
            profileStatusLabel.setStyle("-fx-text-fill: #e23744;");
        }
    }

    @FXML
    private void handleChangePassword(ActionEvent event) {
        if (activeUser == null) return;

        String oldPass = oldPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confPass = confirmPasswordField.getText();

        if (oldPass == null || oldPass.isEmpty() ||
            newPass == null || newPass.isEmpty() ||
            confPass == null || confPass.isEmpty()) {
            passwordStatusLabel.setText("Please fill in all password fields.");
            passwordStatusLabel.setStyle("-fx-text-fill: #e23744;");
            return;
        }

        if (!newPass.equals(confPass)) {
            passwordStatusLabel.setText("New passwords do not match.");
            passwordStatusLabel.setStyle("-fx-text-fill: #e23744;");
            return;
        }

        try {
            boolean success = authService.changePassword(activeUser.getEmail(), oldPass, newPass);
            if (success) {
                passwordStatusLabel.setText("Password changed successfully!");
                passwordStatusLabel.setStyle("-fx-text-fill: #4caf50;");
                oldPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            } else {
                passwordStatusLabel.setText("Incorrect current password.");
                passwordStatusLabel.setStyle("-fx-text-fill: #e23744;");
            }
        } catch (IllegalArgumentException e) {
            passwordStatusLabel.setText(e.getMessage());
            passwordStatusLabel.setStyle("-fx-text-fill: #e23744;");
        }
    }
}
