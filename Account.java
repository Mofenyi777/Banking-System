package bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Abstract base class for all account types. */
public abstract class Account {
    private static int counter = 100000;

    private final String accountNumber;
    private final String branch;
    private final Customer owner;
    protected double balance;
    private final List<Transaction> transactions = new ArrayList<>();

    /** Opens a brand new account with a generated account number. */
    protected Account(Customer owner, String branch, double openingBalance) {
        if (owner == null)
            throw new IllegalArgumentException("An account must be held by a customer.");
        this.accountNumber = "ACC" + (++counter);
        this.owner = owner;
        this.branch = branch;
        this.balance = 0;
        if (openingBalance > 0) deposit(openingBalance, "Opening deposit");
        owner.addAccount(this);
    }

    /** Rebuilds an existing account loaded from the database (no new transactions). */
    protected Account(Customer owner, String accountNumber, String branch, double balance) {
        if (owner == null)
            throw new IllegalArgumentException("An account must be held by a customer.");
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.branch = branch;
        this.balance = balance;
        syncCounter(accountNumber);
        owner.addAccount(this);
    }

    /** Keeps generated account numbers ahead of numbers already stored. */
    public static void syncCounter(String accountNumber) {
        try {
            int n = Integer.parseInt(accountNumber.substring(3));
            if (n > counter) counter = n;
        } catch (RuntimeException e) {
            // not a generated-style number, ignore
        }
    }

    /** Rounds money to 2 decimal places so memory and database always agree. */
    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /** Overloaded deposit: default description. */
    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    /** Overloaded deposit: with description. */
    public void deposit(double amount, String description) {
        double amt = round2(amount);
        if (amt <= 0) throw new IllegalArgumentException("Deposit must be positive.");
        balance = round2(balance + amt);
        record(Transaction.Type.DEPOSIT, amt, description);
    }

    /** Each account type defines its own withdrawal rules (polymorphism). */
    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public abstract String getAccountType();

    protected void record(Transaction.Type type, double amount, String description) {
        transactions.add(new Transaction(type, amount, balance, description));
    }

    /** Used by the DAO layer when loading saved transactions. */
    public void restoreTransaction(Transaction t) {
        transactions.add(t);
    }

    public Transaction getLastTransaction() {
        return transactions.isEmpty() ? null : transactions.get(transactions.size() - 1);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getBranch() { return branch; }
    public Customer getOwner() { return owner; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return Collections.unmodifiableList(transactions); }

    @Override
    public String toString() {
        return String.format("%s [%s] Balance: BWP%.2f", getAccountType(), accountNumber, balance);
    }
}
