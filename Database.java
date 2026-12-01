package bank.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/** Connection factory and schema loader (H2 database stored in ./data/bankdb). */
public final class Database {
    private static String url = "jdbc:h2:./data/bankdb";

    private Database() { }

    /** Tests switch to an in-memory database with this. */
    public static void setUrl(String newUrl) {
        url = newUrl;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    /** Creates the tables if they do not exist yet. */
    public static void init() {
        runSchema(false);
    }

    /** Wipes everything and recreates the tables (used by tests). */
    public static void reset() {
        runSchema(true);
    }

    private static void runSchema(boolean dropFirst) {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            if (dropFirst) st.execute("DROP ALL OBJECTS");
            for (String sql : loadSchema().split(";")) {
                if (!sql.isBlank()) st.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not set up the database: " + e.getMessage(), e);
        }
    }

    private static String loadSchema() {
        try (InputStream in = Database.class.getResourceAsStream("/bank/db/schema.sql")) {
            if (in == null) throw new DataAccessException("schema.sql was not found.");
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return text.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new DataAccessException("Could not read schema.sql", e);
        }
    }
}
