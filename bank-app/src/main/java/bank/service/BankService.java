package bank.service;

import bank.model.*;
import java.util.LinkedHashMap;
import java.util.Map;


public class BankService {
    private static final BankService INSTANCE = new BankService();

    public static BankService getInstance() { return INSTANCE; }

    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, String> passwords = new LinkedHashMap<>();
    private Customer current;

    private BankService() { }

    public Customer register(String firstName, String surname, String address, String password) {
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        Customer c = new Customer(firstName.trim(), surname.trim(), address == null ? "" : address.trim());
        customers.put(c.getCustomerId(), c);
        passwords.put(c.getCustomerId(), password);
        return c;
    }

    public boolean login(String customerId, String password) {
        String id = customerId == null ? "" : customerId.trim().toUpperCase();
        if (customers.containsKey(id) && passwords.get(id).equals(password)) {
            current = customers.get(id);
            return true;
        }
        return false;
    }

    public void logout() { current = null; }

    public Customer getCurrentCustomer() { return current; }

    public Account openAccount(String type, String branch, double opening,
                               String employer, String employerAddress) {
        Customer c = requireLogin();
        if (type == null) throw new IllegalArgumentException("Choose an account type.");
        if (branch == null || branch.isBlank()) throw new IllegalArgumentException("Enter a branch.");
        return switch (type) {
            case "Savings" -> new SavingsAccount(c, branch.trim(), opening);
            case "Investment" -> new InvestmentAccount(c, branch.trim(), opening);
            case "Cheque" -> ChequeAccount.open(c, branch.trim(), opening, employer, employerAddress);
            default -> throw new IllegalArgumentException("Unknown account type.");
        };
    }

    public void deposit(Account account, double amount) {
        requireLogin();
        account.deposit(amount);
    }

    public void withdraw(Account account, double amount) throws InsufficientFundsException {
        requireLogin();
        account.withdraw(amount);
    }

    /** Pays interest to every interest-bearing account; returns the total paid. */
    public double payInterest() {
        double total = 0;
        for (Account a : requireLogin().getAccounts()) {
            if (a instanceof InterestBearing ib) {
                total += ib.calculateMonthlyInterest();
                ib.payInterest();
            }
        }
        return total;
    }

    private Customer requireLogin() {
        if (current == null) throw new IllegalStateException("Not signed in.");
        return current;
    }
}
