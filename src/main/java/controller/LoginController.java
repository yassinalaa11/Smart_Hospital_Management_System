package controller;

import app.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Enums.Role;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<Role> roleComboBox;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        roleComboBox.getItems().setAll(Role.values());
        usernameField.textProperty().addListener((o, a, b) -> Ui.show(errorLabel, false));
        passwordField.textProperty().addListener((o, a, b) -> Ui.show(errorLabel, false));
        roleComboBox.valueProperty().addListener((o, a, b) -> Ui.show(errorLabel, false));
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        Role role = roleComboBox.getValue();
        if (username.isEmpty() || password.isEmpty() || role == null) {
            showError("Enter your username, password and role.");
            return;
        }
        try {
            Ui.manager().login(username, password, role);
            MainApp.showScreen("/view/Home.fxml", 1360, 840);
        } catch (IllegalArgumentException e) {
            showError("Invalid username, password, or role.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not open the workspace: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        Ui.show(errorLabel, true);
    }
}
