package bank.model;

import java.time.LocalDateTime;

public class Transaction {
    public enum Type { DEPOSIT, WITHDRAWAL, INTEREST }

    private final Type type;
    private final double amount;
    private final double balanceAfter;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(Type type, double amount, double balanceAfter, String description) {
        this(type, amount, balanceAfter, description, LocalDateTime.now());
    }

    /** Used when a transaction is loaded back from the database. */
    public Transaction(Type type, double amount, double balanceAfter, String description,
                       LocalDateTime timestamp) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = timestamp;
    }

    public Type getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("%s | %-10s | BWP%10.2f | Bal: BWP%10.2f | %s",
                timestamp.withNano(0), type, amount, balanceAfter, description);
    }
}
