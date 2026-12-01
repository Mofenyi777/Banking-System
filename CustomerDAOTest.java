package bank.dao;

import static org.junit.jupiter.api.Assertions.*;

import bank.model.Customer;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerDAOTest {
    private final CustomerDAO dao = new CustomerDAO();

    @BeforeEach
    void setUp() {
        TestDb.fresh();
    }

    private Customer saveCustomer(String first, String surname) {
        Customer c = new Customer(first, surname, "Plot 1, Gaborone");
        dao.create(c, "hash-" + first);
        return c;
    }

    @Test
    void createThenFindById_returnsTheSameData() {
        Customer saved = saveCustomer("Thato", "Molefe");

        Customer loaded = dao.findById(saved.getCustomerId());

        assertNotNull(loaded);
        assertEquals("Thato", loaded.getFirstName());
        assertEquals("Molefe", loaded.getSurname());
        assertEquals("Plot 1, Gaborone", loaded.getAddress());
    }

    @Test
    void findById_unknownId_returnsNull() {
        assertNull(dao.findById("C9999"));
    }

    @Test
    void passwordHash_isStoredAndRead() {
        Customer saved = saveCustomer("Neo", "Kgosi");

        assertEquals("hash-Neo", dao.findPasswordHash(saved.getCustomerId()));
    }

    @Test
    void findAll_returnsEveryCustomer() {
        saveCustomer("Thato", "Molefe");
        saveCustomer("Neo", "Kgosi");

        List<Customer> all = dao.findAll();

        assertEquals(2, all.size());
        assertEquals(2, dao.count());
    }

    @Test
    void update_changesTheStoredValues() {
        Customer c = saveCustomer("Thato", "Molefe");
        c.setSurname("Seretse");
        c.setAddress("Plot 99, Maun");

        dao.update(c);

        Customer loaded = dao.findById(c.getCustomerId());
        assertEquals("Seretse", loaded.getSurname());
        assertEquals("Plot 99, Maun", loaded.getAddress());
    }

    @Test
    void delete_removesTheCustomer() {
        Customer c = saveCustomer("Thato", "Molefe");

        dao.delete(c.getCustomerId());

        assertNull(dao.findById(c.getCustomerId()));
        assertEquals(0, dao.count());
    }
}
