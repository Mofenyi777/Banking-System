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

    public Customer(String firstName, String surname, String address) {
        if (firstName == null || firstName.isBlank() || surname == null || surname.isBlank())
            throw new IllegalArgumentException("First name and surname are required.");
        this.customerId = "C" + (++counter);
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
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
