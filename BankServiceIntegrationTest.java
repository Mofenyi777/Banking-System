package bank.service;

import static org.junit.jupiter.api.Assertions.*;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.Database;
import bank.model.Account;
import bank.model.Customer;
import bank.model.InsufficientFundsException;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Integration test: BankService (controller side) -> model rules -> DAO classes -> database.
 * It checks the data by reading it back with brand-new objects.
 */
class BankServiceIntegrationTest {
    private static BankService bank;

    @BeforeAll
    static void setUp() {
        Database.setUrl("jdbc:h2:mem:banktest_integration;DB_CLOSE_DELAY=-1");
        Database.reset();
        bank = BankService.getInstance();
    }

    private Account find(List<Account> accounts, String type) {
        return accounts.stream().filter(a -> a.getAccountType().equals(type)).findFirst().orElseThrow();
    }

    @Test
    void registerThenLogin_worksWithTheRightPasswordOnly() {
        Customer c = bank.register("Lerato", "Modise", "Plot 5, Gaborone", "secret1");
        bank.logout();

        assertFalse(bank.login(c.getCustomerId(), "wrong-password"));
        assertTrue(bank.login(c.getCustomerId(), "secret1"));
        assertEquals("Lerato", bank.getCurrentCustomer().getFirstName());
    }

    @Test
    void fullUserFlow_isSavedInTheDatabase() throws Exception {
        Customer c = bank.register("Neo", "Kgosi", "Block 8, Francistown", "secret1");
        assertTrue(bank.login(c.getCustomerId(), "secret1"));

        Account savings = bank.openAccount("Savings", "Main Branch", 1000, null, null);
        Account investment = bank.openAccount("Investment", "Main Branch", 500, null, null);
        Account cheque = bank.openAccount("Cheque", "Main Branch", 0, "Acme Ltd", "Gaborone");

        bank.deposit(cheque, 200);
        bank.deposit(investment, 1.00);                   // balance 501.00
        bank.withdraw(investment, 101);                   // balance 400.00
        double interest = bank.payInterest();             // 0.50 + 20.00

        assertEquals(20.50, interest, 0.001);

        // read everything back from the database using new objects
        Customer fresh = new CustomerDAO().findById(c.getCustomerId());
        List<Account> saved = new AccountDAO().findByCustomer(fresh);

        assertEquals(3, saved.size());
        assertEquals(1000.50, find(saved, "Savings").getBalance(), 0.001);
        assertEquals(420.00, find(saved, "Investment").getBalance(), 0.001);
        assertEquals(200.00, find(saved, "Cheque").getBalance(), 0.001);

        assertEquals(2, find(saved, "Savings").getTransactions().size());     // deposit, interest
        assertEquals(4, find(saved, "Investment").getTransactions().size());  // deposit, deposit, withdrawal, interest
        assertEquals(1, find(saved, "Cheque").getTransactions().size());      // deposit
    }

    @Test
    void savingsWithdrawal_isBlockedAndNothingChanges() {
        Customer c = bank.register("Kabelo", "Seretse", "Plot 45, Maun", "secret1");
        bank.login(c.getCustomerId(), "secret1");
        Account savings = bank.openAccount("Savings", "Main Branch", 300, null, null);

        assertThrows(UnsupportedOperationException.class, () -> bank.withdraw(savings, 50));

        Customer fresh = new CustomerDAO().findById(c.getCustomerId());
        Account saved = new AccountDAO().findByCustomer(fresh).get(0);
        assertEquals(300.00, saved.getBalance(), 0.001);
    }

    @Test
    void withdrawingMoreThanTheBalance_isRejected() {
        Customer c = bank.register("Boitumelo", "Phiri", "Block 3, Serowe", "secret1");
        bank.login(c.getCustomerId(), "secret1");
        Account investment = bank.openAccount("Investment", "Main Branch", 600, null, null);

        assertThrows(InsufficientFundsException.class, () -> bank.withdraw(investment, 1000));
        assertEquals(600.00, investment.getBalance(), 0.001);
    }
}
