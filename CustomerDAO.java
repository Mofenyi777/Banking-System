package bank.dao;

import bank.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    /** Create */
    public void create(Customer c, String passwordHash) {
        String sql = "INSERT INTO customers (customer_id, first_name, surname, address, password_hash) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getSurname());
            ps.setString(4, c.getAddress());
            ps.setString(5, passwordHash);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save customer: " + e.getMessage(), e);
        }
    }

    /** Read one (returns null if not found). */
    public Customer findById(String customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read customer: " + e.getMessage(), e);
        }
    }

    public String findPasswordHash(String customerId) {
        String sql = "SELECT password_hash FROM customers WHERE customer_id = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read password: " + e.getMessage(), e);
        }
    }

    /** Read all */
    public List<Customer> findAll() {
        List<Customer> result = new ArrayList<>();
        try (Connection con = Database.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY customer_id")) {
            while (rs.next()) result.add(map(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Could not read customers: " + e.getMessage(), e);
        }
        return result;
    }

    /** Update name and address. */
    public void update(Customer c) {
        String sql = "UPDATE customers SET first_name = ?, surname = ?, address = ? WHERE customer_id = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update customer: " + e.getMessage(), e);
        }
    }

    /** Delete (their accounts and transactions are deleted too). */
    public void delete(String customerId) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete customer: " + e.getMessage(), e);
        }
    }

    public int count() {
        try (Connection con = Database.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM customers")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Could not count customers: " + e.getMessage(), e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getString("customer_id"), rs.getString("first_name"),
                rs.getString("surname"), rs.getString("address"));
    }
}
