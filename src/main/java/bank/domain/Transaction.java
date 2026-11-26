package bank.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Transaction {
    private final String transactionId;
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime timestamp;
    private final String description;

    public Transaction(TransactionType type, double amount, double balanceAfter, String description) {
        this(UUID.randomUUID().toString(), type, amount, balanceAfter, LocalDateTime.now(), description);
    }

    public Transaction(String transactionId, TransactionType type, double amount,
                       double balanceAfter, LocalDateTime timestamp, String description) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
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

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        String timeStr = timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        return String.format("[%s] %-10s | BWP %10.2f | Bal: BWP %10.2f | %s",
                timeStr, type, amount, balanceAfter, description);
    }
}
