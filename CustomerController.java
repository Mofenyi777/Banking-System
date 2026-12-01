package bank.controller;

import bank.dao.DataAccessException;
import bank.model.Customer;
import bank.service.BankService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class CustomerController {
    @FXML private TextField firstNameField;
    @FXML private TextField surnameField;
    @FXML private TextField addressField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private Label errorLabel;

    private final BankService bank = BankService.getInstance();

    @FXML
    private void onRegister() {
        if (!passwordField.getText().equals(confirmField.getText())) {
            errorLabel.setText("Passwords do not match.");
            return;
        }
        try {
            Customer c = bank.register(firstNameField.getText(), surnameField.getText(),
                    addressField.getText(), passwordField.getText());
            bank.setNotice("Registered. Your customer ID is " + c.getCustomerId() + ". Sign in below.");
            SceneNavigator.show("LoginView", "Bank - Sign in");
        } catch (IllegalArgumentException | DataAccessException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        SceneNavigator.show("LoginView", "Bank - Sign in");
    }
}
