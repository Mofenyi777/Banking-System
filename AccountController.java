package bank.controller;

import bank.dao.DataAccessException;
import bank.model.Account;
import bank.model.InsufficientFundsException;
import bank.model.Transaction;
import bank.service.BankService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class AccountController {
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private TableView<Account> accountTable;
    @FXML private TableColumn<Account, String> numberCol;
    @FXML private TableColumn<Account, String> typeCol;
    @FXML private TableColumn<Account, String> branchCol;
    @FXML private TableColumn<Account, Double> balanceCol;
    @FXML private ListView<String> historyList;
    @FXML private ComboBox<String> typeBox;
    @FXML private TextField branchField;
    @FXML private TextField openingField;
    @FXML private TextField employerField;
    @FXML private TextField employerAddressField;
    @FXML private TextField amountField;

    private final BankService bank = BankService.getInstance();

    @FXML
    private void initialize() {
        welcomeLabel.setText("Welcome, " + bank.getCurrentCustomer().getFirstName()
                + " (" + bank.getCurrentCustomer().getCustomerId() + ")");

        numberCol.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("accountType"));
        branchCol.setCellValueFactory(new PropertyValueFactory<>("branch"));
        balanceCol.setCellValueFactory(new PropertyValueFactory<>("balance"));
        balanceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("BWP %,.2f", value));
            }
        });

        typeBox.setItems(FXCollections.observableArrayList("Savings", "Investment", "Cheque"));
        typeBox.valueProperty().addListener((obs, old, type) -> {
            boolean cheque = "Cheque".equals(type);
            employerField.setDisable(!cheque);
            employerAddressField.setDisable(!cheque);
        });
        employerField.setDisable(true);
        employerAddressField.setDisable(true);

        accountTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, selected) -> showHistory(selected));
        refreshTable();
    }

    @FXML
    private void onOpenAccount() {
        try {
            bank.openAccount(typeBox.getValue(), branchField.getText(), parseAmount(openingField, true),
                    employerField.getText(), employerAddressField.getText());
            refreshTable();
            clearOpenForm();
            info("Account opened.");
        } catch (IllegalArgumentException | DataAccessException e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void onDeposit() {
        Account a = selected();
        if (a == null) return;
        try {
            bank.deposit(a, parseAmount(amountField, false));
            afterTransaction(a, "Deposit successful.");
        } catch (IllegalArgumentException | DataAccessException e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void onWithdraw() {
        Account a = selected();
        if (a == null) return;
        try {
            bank.withdraw(a, parseAmount(amountField, false));
            afterTransaction(a, "Withdrawal successful.");
        } catch (InsufficientFundsException | IllegalArgumentException
                 | UnsupportedOperationException | DataAccessException e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void onPayInterest() {
        try {
            double total = bank.payInterest();
            afterTransaction(accountTable.getSelectionModel().getSelectedItem(),
                    String.format("Interest paid: BWP %,.2f in total.", total));
        } catch (DataAccessException e) {
            error(e.getMessage());
        }
    }

    @FXML
    private void onLogout() {
        bank.logout();
        SceneNavigator.show("LoginView", "Bank - Sign in");
    }

    // ---- helpers (GUI logic only) ----

    private Account selected() {
        Account a = accountTable.getSelectionModel().getSelectedItem();
        if (a == null) error("Select an account in the table first.");
        return a;
    }

    private double parseAmount(TextField field, boolean allowEmpty) {
        String text = field.getText().trim();
        if (text.isEmpty() && allowEmpty) return 0;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount.");
        }
    }

    private void afterTransaction(Account a, String message) {
        refreshTable();
        if (a != null) accountTable.getSelectionModel().select(a);
        showHistory(a);
        amountField.clear();
        info(message);
    }

    private void refreshTable() {
        accountTable.setItems(FXCollections.observableArrayList(bank.getCurrentCustomer().getAccounts()));
        accountTable.refresh();
    }

    private void showHistory(Account a) {
        historyList.getItems().clear();
        if (a == null) return;
        for (Transaction t : a.getTransactions()) historyList.getItems().add(t.toString());
    }

    private void clearOpenForm() {
        typeBox.setValue(null);
        branchField.clear();
        openingField.clear();
        employerField.clear();
        employerAddressField.clear();
    }

    private void info(String msg) {
        statusLabel.getStyleClass().remove("error");
        statusLabel.setText(msg);
    }

    private void error(String msg) {
        if (!statusLabel.getStyleClass().contains("error")) statusLabel.getStyleClass().add("error");
        statusLabel.setText(msg);
    }
}
