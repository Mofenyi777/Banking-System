package bank.dao;

import static org.junit.jupiter.api.Assertions.*;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountDAOTest {
    private final CustomerDAO customerDao = new CustomerDAO();
    private final AccountDAO accountDao = new AccountDAO();
    private final TransactionDAO transactionDao = new TransactionDAO();

    private Customer owner;

    @BeforeEach
    void setUp() {
        TestDb.fresh();
        owner = new Customer("Thato", "Molefe", "Plot 1, Gaborone");
        customerDao.create(owner, "hash");
    }

    @Test
    void createSavings_thenFindByNumber_returnsASavingsAccount() {
        Account saved = new SavingsAccount(owner, "Main Branch", 1000);
        accountDao.create(saved);

        Account loaded = accountDao.findByNumber(saved.getAccountNumber(), owner);

        assertNotNull(loaded);
        assertInstanceOf(SavingsAccount.class, loaded);
        assertEquals("Main Branch", loaded.getBranch());
        assertEquals(1000.00, loaded.getBalance(), 0.001);
    }

    @Test
    void createCheque_keepsTheEmployerDetails() {
        ChequeAccount saved = ChequeAccount.open(owner, "Francistown", 2000, "Acme Ltd", "Gaborone");
        accountDao.create(saved);

        Account loaded = accountDao.findByNumber(saved.getAccountNumber(), owner);

        ChequeAccount cheque = assertInstanceOf(ChequeAccount.class, loaded);
        assertEquals("Acme Ltd", cheque.getCompanyName());
        assertEquals("Gaborone", cheque.getCompanyAddress());
    }

    @Test
    void findByNumber_unknownNumber_returnsNull() {
        assertNull(accountDao.findByNumber("ACC000000", owner));
    }

    @Test
    void findByCustomer_returnsAllTheirAccounts() {
        accountDao.create(new SavingsAccount(owner, "Main Branch", 500));
        accountDao.create(new InvestmentAccount(owner, "Main Branch", 800));

        Customer fresh = customerDao.findById(owner.getCustomerId());
        List<Account> accounts = accountDao.findByCustomer(fresh);

        assertEquals(2, accounts.size());
    }

    @Test
    void updateBalance_savesTheNewBalance() {
        Account saved = new SavingsAccount(owner, "Main Branch", 1000);
        accountDao.create(saved);

        saved.deposit(250);
        accountDao.updateBalance(saved);

        Account loaded = accountDao.findByNumber(saved.getAccountNumber(), owner);
        assertEquals(1250.00, loaded.getBalance(), 0.001);
    }

    @Test
    void loadedAccount_includesItsSavedTransactions() throws Exception {
        ChequeAccount saved = ChequeAccount.open(owner, "Main Branch", 100, "Acme Ltd", "Gaborone");
        saved.deposit(50);
        saved.withdraw(30);
        accountDao.create(saved);
        for (Transaction t : saved.getTransactions())
            transactionDao.insert(saved.getAccountNumber(), t);

        Account loaded = accountDao.findByNumber(saved.getAccountNumber(), owner);

        assertEquals(3, loaded.getTransactions().size());
        assertEquals(120.00, loaded.getBalance(), 0.001);
    }

    @Test
    void delete_removesTheAccount() {
        Account saved = new SavingsAccount(owner, "Main Branch", 1000);
        accountDao.create(saved);

        accountDao.delete(saved.getAccountNumber());

        assertNull(accountDao.findByNumber(saved.getAccountNumber(), owner));
        assertEquals(0, accountDao.count());
    }

    @Test
    void deletingACustomer_removesTheirAccounts() {
        accountDao.create(new SavingsAccount(owner, "Main Branch", 1000));

        customerDao.delete(owner.getCustomerId());

        assertEquals(0, accountDao.count());
    }
}
