package bank.dao;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import bank.util.PasswordHasher;

/** Inserts the 10 sample customers (with accounts and transactions) when the database is empty. */
public class DataSeeder {
    public static final String DEFAULT_PASSWORD = "pass1234";

    private final CustomerDAO customerDao = new CustomerDAO();
    private final AccountDAO accountDao = new AccountDAO();
    private final TransactionDAO transactionDao = new TransactionDAO();

    /** Returns true if sample data was inserted. */
    public boolean seedIfEmpty() {
        if (customerDao.count() > 0) return false;
        seed();
        return true;
    }

    public void seed() {
        String[][] people = {
            {"Thato", "Molefe", "Plot 12, Gaborone"},
            {"Neo", "Kgosi", "Block 8, Francistown"},
            {"Kabelo", "Seretse", "Plot 45, Maun"},
            {"Lerato", "Modise", "Extension 9, Gaborone"},
            {"Tebogo", "Sebego", "Plot 7, Palapye"},
            {"Boitumelo", "Phiri", "Block 3, Serowe"},
            {"Onkabetse", "Dube", "Plot 101, Kasane"},
            {"Gorata", "Mokgosi", "Extension 14, Lobatse"},
            {"Kagiso", "Ramotswe", "Plot 22, Mochudi"},
            {"Mpho", "Tau", "Block 6, Molepolole"}
        };
        String hash = PasswordHasher.hash(DEFAULT_PASSWORD);

        for (int i = 0; i < people.length; i++) {
            Customer c = new Customer(people[i][0], people[i][1], people[i][2]);
            customerDao.create(c, hash);

            save(new SavingsAccount(c, "Main Branch", 1000 + i * 250));
            if (i % 2 == 0) save(new InvestmentAccount(c, "Main Branch", 500 + i * 100));
            if (i % 3 == 0) save(ChequeAccount.open(c, "Francistown", 2000, "Sefalana Holdings", "Gaborone"));
        }
    }

    private void save(Account account) {
        accountDao.create(account);
        for (Transaction t : account.getTransactions())
            transactionDao.insert(account.getAccountNumber(), t);
    }
}
