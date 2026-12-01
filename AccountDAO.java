package bank.dao;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    private final TransactionDAO transactionDao = new TransactionDAO();

    /** Create */
    public void create(Account a) {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, branch, balance, "
                + "employer_name, employer_address) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, a.getOwner().getCustomerId());
            ps.setString(3, a.getAccountType());
            ps.setString(4, a.getBranch());
            ps.setDouble(5, a.getBalance());
            if (a instanceof ChequeAccount cheque) {
                ps.setString(6, cheque.getCompanyName());
                ps.setString(7, cheque.getCompanyAddress());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save account: " + e.getMessage(), e);
        }
    }

    /** Read one (returns null if not found or not owned by this customer). */
    public Account findByNumber(String accountNumber, Customer owner) {
        String sql = "SELECT * FROM accounts WHERE account_number = ? AND customer_id = ?";
        Account account = null;
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, owner.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) account = map(rs, owner);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read account: " + e.getMessage(), e);
        }
        if (account != null) loadTransactions(account);
        return account;
    }

    /** Read all accounts held by a customer (they are added to the customer object). */
    public List<Account> findByCustomer(Customer owner) {
        List<Account> result = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, owner.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs, owner));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read accounts: " + e.getMessage(), e);
        }
        for (Account a : result) loadTransactions(a);
        return result;
    }

    /** Update the stored balance. */
    public void updateBalance(Account a) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, a.getBalance());
            ps.setString(2, a.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update account: " + e.getMessage(), e);
        }
    }

    /** Delete (its transactions are deleted too). */
    public void delete(String accountNumber) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete account: " + e.getMessage(), e);
        }
    }

    public int count() {
        try (Connection con = Database.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM accounts")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Could not count accounts: " + e.getMessage(), e);
        }
    }

    /** Moves the account-number generator past every number already stored. */
    public void syncCounters() {
        try (Connection con = Database.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT account_number FROM accounts")) {
            while (rs.next()) Account.syncCounter(rs.getString(1));
        } catch (SQLException e) {
            throw new DataAccessException("Could not read account numbers: " + e.getMessage(), e);
        }
    }

    private Account map(ResultSet rs, Customer owner) throws SQLException {
        String number = rs.getString("account_number");
        String branch = rs.getString("branch");
        double balance = rs.getDouble("balance");
        String type = rs.getString("account_type");
        return switch (type) {
            case "Savings" -> SavingsAccount.restore(owner, number, branch, balance);
            case "Investment" -> InvestmentAccount.restore(owner, number, branch, balance);
            case "Cheque" -> ChequeAccount.restore(owner, number, branch, balance,
                    rs.getString("employer_name"), rs.getString("employer_address"));
            default -> throw new DataAccessException("Unknown account type: " + type);
        };
    }

    private void loadTransactions(Account account) {
        for (Transaction t : transactionDao.findByAccount(account.getAccountNumber()))
            account.restoreTransaction(t);
    }
}
