package bank.service;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.DataSeeder;
import bank.dao.Database;
import bank.dao.TransactionDAO;
import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InsufficientFundsException;
import bank.model.InterestBearing;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import bank.util.PasswordHasher;

/**
 * Application service used by the controllers. Applies the business rules through the model
 * and saves every change through the DAO classes.
 */
public class BankService {
    private static final BankService INSTANCE = new BankService();

    public static BankService getInstance() { return INSTANCE; }

    private final CustomerDAO customerDao = new CustomerDAO();
    private final AccountDAO accountDao = new AccountDAO();
    private final TransactionDAO transactionDao = new TransactionDAO();

    private Customer current;
    private String notice;

    private BankService() {
        Database.init();
        customerDao.findAll();       // brings the customer ID counter up to date
        accountDao.syncCounters();   // brings the account number counter up to date
        new DataSeeder().seedIfEmpty();
    }

    public void setNotice(String n) { notice = n; }

    public String takeNotice() {
        String n = notice;
        notice = null;
        return n;
    }

    public Customer register(String firstName, String surname, String address, String password) {
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        Customer c = new Customer(firstName.trim(), surname.trim(), address == null ? "" : address.trim());
        customerDao.create(c, PasswordHasher.hash(password));
        return c;
    }

    public boolean login(String customerId, String password) {
        String id = customerId == null ? "" : customerId.trim().toUpperCase();
        String storedHash = customerDao.findPasswordHash(id);
        if (storedHash == null || !storedHash.equals(PasswordHasher.hash(password))) return false;

        Customer c = customerDao.findById(id);
        accountDao.findByCustomer(c);   // loads their accounts and transactions into the customer
        current = c;
        return true;
    }

    public void logout() { current = null; }

    public Customer getCurrentCustomer() { return current; }

    public Account openAccount(String type, String branch, double opening,
                               String employer, String employerAddress) {
        Customer c = requireLogin();
        if (type == null) throw new IllegalArgumentException("Choose an account type.");
        if (branch == null || branch.isBlank()) throw new IllegalArgumentException("Enter a branch.");
        Account account = switch (type) {
            case "Savings" -> new SavingsAccount(c, branch.trim(), opening);
            case "Investment" -> new InvestmentAccount(c, branch.trim(), opening);
            case "Cheque" -> ChequeAccount.open(c, branch.trim(), opening, employer, employerAddress);
            default -> throw new IllegalArgumentException("Unknown account type.");
        };
        accountDao.create(account);
        for (Transaction t : account.getTransactions())
            transactionDao.insert(account.getAccountNumber(), t);
        return account;
    }

    public void deposit(Account account, double amount) {
        requireLogin();
        account.deposit(amount);
        saveChange(account);
    }

    public void withdraw(Account account, double amount) throws InsufficientFundsException {
        requireLogin();
        account.withdraw(amount);
        saveChange(account);
    }

    /** Pays interest to every interest-bearing account; returns the total paid. */
    public double payInterest() {
        double total = 0;
        for (Account a : requireLogin().getAccounts()) {
            if (a instanceof InterestBearing ib) {
                double interest = ib.calculateMonthlyInterest();
                if (interest > 0) {
                    ib.payInterest();
                    saveChange(a);
                    total += interest;
                }
            }
        }
        return total;
    }

    /** Saves the new balance and the newest transaction of an account. */
    private void saveChange(Account a) {
        accountDao.updateBalance(a);
        Transaction t = a.getLastTransaction();
        if (t != null) transactionDao.insert(a.getAccountNumber(), t);
    }

    private Customer requireLogin() {
        if (current == null) throw new IllegalStateException("Not signed in.");
        return current;
    }
}
