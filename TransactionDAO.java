package bank.dao;

import bank.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Transactions are a ledger: they are created and read, never edited. */
public class TransactionDAO {

    /** Create */
    public void insert(String accountNumber, Transaction t) {
        String sql = "INSERT INTO transactions (account_number, txn_type, amount, balance_after, description, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, t.getType().name());
            ps.setDouble(3, t.getAmount());
            ps.setDouble(4, t.getBalanceAfter());
            ps.setString(5, t.getDescription());
            ps.setTimestamp(6, Timestamp.valueOf(t.getTimestamp()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save transaction: " + e.getMessage(), e);
        }
    }

    /** Read all for one account, oldest first. */
    public List<Transaction> findByAccount(String accountNumber) {
        List<Transaction> result = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY id";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Transaction(
                            Transaction.Type.valueOf(rs.getString("txn_type")),
                            rs.getDouble("amount"),
                            rs.getDouble("balance_after"),
                            rs.getString("description"),
                            rs.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read transactions: " + e.getMessage(), e);
        }
        return result;
    }
}
