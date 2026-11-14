package bank.dao;

import bank.domain.Transaction;
import bank.domain.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void save(Transaction transaction, String accountNumber) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            save(conn, transaction, accountNumber);
        } catch (SQLException e) {
            throw new RuntimeException("Error saving transaction", e);
        }
    }

    public void save(Connection conn, Transaction transaction, String accountNumber) throws SQLException {
        String sql = """
                MERGE INTO transactions (transaction_id, account_number, type, amount, time_stamp, balance_after, description)
                KEY (transaction_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, transaction.getTransactionId());
            stmt.setString(2, accountNumber);
            stmt.setString(3, transaction.getType().name());
            stmt.setDouble(4, transaction.getAmount());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.getTimestamp()));
            stmt.setDouble(6, transaction.getBalanceAfter());
            stmt.setString(7, transaction.getDescription());
            stmt.executeUpdate();
        }
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY time_stamp DESC";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(new Transaction(
                            rs.getString("transaction_id"),
                            TransactionType.valueOf(rs.getString("type")),
                            rs.getDouble("amount"),
                            rs.getTimestamp("time_stamp").toLocalDateTime(),
                            rs.getDouble("balance_after"),
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading transactions", e);
        }
        return transactions;
    }
}