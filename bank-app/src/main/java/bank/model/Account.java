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

    /** Overloaded deposit: default description. */
    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    /** Overloaded deposit: with description. */
    public void deposit(double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive.");
        balance += amount;
        record(Transaction.Type.DEPOSIT, amount, description);
    }

    /** Each account type defines its own withdrawal rules (polymorphism). */
    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public abstract String getAccountType();

    protected void record(Transaction.Type type, double amount, String description) {
        transactions.add(new Transaction(type, amount, balance, description));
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
