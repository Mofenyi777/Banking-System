package bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private static int counter = 1000;

    private final String customerId;
    private String firstName;
    private String surname;
    private String address;
    private final List<Account> accounts = new ArrayList<>();

    /** Creates a new customer with a generated ID. */
    public Customer(String firstName, String surname, String address) {
        this("C" + (++counter), firstName, surname, address);
    }

    /** Used when a customer is loaded back from the database. */
    public Customer(String customerId, String firstName, String surname, String address) {
        if (firstName == null || firstName.isBlank() || surname == null || surname.isBlank())
            throw new IllegalArgumentException("First name and surname are required.");
        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        syncCounter(customerId);
    }

    /** Keeps generated IDs ahead of IDs already stored in the database. */
    public static void syncCounter(String id) {
        try {
            int n = Integer.parseInt(id.substring(1));
            if (n > counter) counter = n;
        } catch (RuntimeException e) {
            // not a generated-style ID, ignore
        }
    }

    /** Called by Account's constructor so an account is always held by a customer. */
    void addAccount(Account account) {
        accounts.add(account);
    }

    public Account findAccount(String accountNumber) {
        for (Account a : accounts)
            if (a.getAccountNumber().equals(accountNumber)) return a;
        return null;
    }

    public String getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getAddress() { return address; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setSurname(String surname) { this.surname = surname; }
    public void setAddress(String address) { this.address = address; }
    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }

    @Override
    public String toString() {
        return customerId + " - " + firstName + " " + surname;
    }
}
