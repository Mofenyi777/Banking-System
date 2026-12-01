package bank.controller;

import bank.dao.DataAccessException;
import bank.service.BankService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField customerIdField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Label noticeLabel;

    private final BankService bank = BankService.getInstance();

    @FXML
    private void initialize() {
        String n = bank.takeNotice();
        if (n != null) noticeLabel.setText(n);
    }

    @FXML
    private void onLogin() {
        if (customerIdField.getText().isBlank() || passwordField.getText().isEmpty()) {
            errorLabel.setText("Enter your customer ID and password.");
            return;
        }
        try {
            if (bank.login(customerIdField.getText(), passwordField.getText())) {
                SceneNavigator.show("AccountView", "Bank - My accounts");
            } else {
                errorLabel.setText("Customer ID or password is incorrect.");
            }
        } catch (DataAccessException e) {
            errorLabel.setText("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void onRegister() {
        SceneNavigator.show("CustomerView", "Bank - Register");
    }
}
