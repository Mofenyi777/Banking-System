package bank.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Prints the stored records so you can show them at the presentation.
 * Close the banking app first (the database file can only be open in one program).
 */
public class DbReport {
    public static void main(String[] args) throws SQLException {
        Database.init();
        try (Connection con = Database.getConnection(); Statement st = con.createStatement()) {
            print(st, "CUSTOMERS",
                    "SELECT customer_id, first_name, surname, address FROM customers ORDER BY customer_id");
            print(st, "ACCOUNTS",
                    "SELECT account_number, customer_id, account_type, branch, balance FROM accounts ORDER BY account_number");
            print(st, "LATEST 15 TRANSACTIONS",
                    "SELECT account_number, txn_type, amount, balance_after, created_at "
                            + "FROM transactions ORDER BY id DESC LIMIT 15");
        }
    }

    private static void print(Statement st, String title, String sql) throws SQLException {
        System.out.println("\n=== " + title + " ===");
        try (ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            int rows = 0;
            StringBuilder header = new StringBuilder();
            for (int i = 1; i <= cols; i++) header.append(String.format("%-22s", md.getColumnLabel(i)));
            System.out.println(header);
            while (rs.next()) {
                StringBuilder line = new StringBuilder();
                for (int i = 1; i <= cols; i++) line.append(String.format("%-22s", rs.getString(i)));
                System.out.println(line);
                rows++;
            }
            System.out.println("(" + rows + " rows)");
        }
    }
}
