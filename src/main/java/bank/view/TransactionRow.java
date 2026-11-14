package bank.view;

import bank.domain.Transaction;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * One row of the transaction history table. It holds ready-to-display text,
 * so the table does not need any formatting code of its own.
 * The table reads the values through the getters (getDate, getType, ...).
 */
public class TransactionRow {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String date;
    private final String type;
    private final String amount;
    private final String balanceAfter;
    private final String description;

    public TransactionRow(Transaction transaction) {
        this.date = transaction.getTimestamp().format(DATE_FORMAT);
        this.type = transaction.getType().name();
        this.amount = String.format(Locale.US, "%,.2f", transaction.getAmount());
        this.balanceAfter = String.format(Locale.US, "%,.2f", transaction.getBalanceAfter());
        this.description = transaction.getDescription() == null ? "" : transaction.getDescription();
    }

    public String getDate() { return date; }
    public String getType() { return type; }
    public String getAmount() { return amount; }
    public String getBalanceAfter() { return balanceAfter; }
    public String getDescription() { return description; }
}

