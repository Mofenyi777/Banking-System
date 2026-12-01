package bank.dao;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DataSeederTest {
    private final CustomerDAO customerDao = new CustomerDAO();
    private final AccountDAO accountDao = new AccountDAO();

    @BeforeEach
    void setUp() {
        TestDb.fresh();
    }

    @Test
    void seedIfEmpty_inserts10Customers() {
        assertTrue(new DataSeeder().seedIfEmpty());

        assertEquals(10, customerDao.count());
        assertTrue(accountDao.count() >= 10);
    }

    @Test
    void seedIfEmpty_doesNothingWhenDataAlreadyExists() {
        DataSeeder seeder = new DataSeeder();
        seeder.seedIfEmpty();

        assertFalse(seeder.seedIfEmpty());
        assertEquals(10, customerDao.count());
    }
}
