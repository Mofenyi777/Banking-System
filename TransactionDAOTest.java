package bank.dao;

import static org.junit.jupiter.api.Assertions.*;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransactionDAOTest {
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

    private void saveWithTransactions(Account account) {
        accountDao.create(account);
        for (Transaction t : account.getTransactions())
            transactionDao.insert(account.getAccountNumber(), t);
    }

    @Test
    void insertThenFindByAccount_returnsTheTransaction() {
        Account account = new SavingsAccount(owner, "Main Branch", 100);
        saveWithTransactions(account);

        List<Transaction> loaded = transactionDao.findByAccount(account.getAccountNumber());

        assertEquals(1, loaded.size());
        assertEquals(Transaction.Type.DEPOSIT, loaded.get(0).getType());
        assertEquals(100.00, loaded.get(0).getAmount(), 0.001);
        assertEquals(100.00, loaded.get(0).getBalanceAfter(), 0.001);
    }

    @Test
    void findByAccount_keepsTheOrderTheyHappened() throws Exception {
        ChequeAccount account = ChequeAccount.open(owner, "Main Branch", 100, "Acme Ltd", "Gaborone");
        account.deposit(50);
        account.withdraw(30);
        saveWithTransactions(account);

        List<Transaction> loaded = transactionDao.findByAccount(account.getAccountNumber());

        assertEquals(3, loaded.size());
        assertEquals(Transaction.Type.DEPOSIT, loaded.get(0).getType());
        assertEquals(Transaction.Type.DEPOSIT, loaded.get(1).getType());
        assertEquals(Transaction.Type.WITHDRAWAL, loaded.get(2).getType());
    }

    @Test
    void findByAccount_unknownAccount_returnsEmptyList() {
        assertTrue(transactionDao.findByAccount("ACC000000").isEmpty());
    }

    @Test
    void deletingTheAccount_removesItsTransactions() {
        Account account = new SavingsAccount(owner, "Main Branch", 100);
        saveWithTransactions(account);

        accountDao.delete(account.getAccountNumber());

        assertTrue(transactionDao.findByAccount(account.getAccountNumber()).isEmpty());
    }
}
