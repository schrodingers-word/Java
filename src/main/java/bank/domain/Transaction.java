package bank.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private final String transactionId;
    private final TransactionType type;
    private final double amount;
    private final LocalDateTime timestamp;
    private final double balanceAfter;
    private final String description;

    public Transaction(TransactionType type, double amount, double balanceAfter) {
        this(type, amount, balanceAfter, type != null ? type.name() : null);
    }

    public Transaction(TransactionType type, double amount, double balanceAfter, String description) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        this.transactionId = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.balanceAfter = balanceAfter;
        this.description = description;
    }

    public Transaction(String transactionId, TransactionType type, double amount,
                       LocalDateTime timestamp, double balanceAfter, String description) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.balanceAfter = balanceAfter;
        this.description = description;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: %.2f | Balance: %.2f (%s)",
                timestamp, type, amount, balanceAfter, description);
    }
}