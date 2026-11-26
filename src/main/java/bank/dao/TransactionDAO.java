package bank.dao;

import bank.domain.Transaction;
import bank.domain.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void save(Transaction transaction, String accountNumber) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            save(transaction, accountNumber, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction: " + transaction.getTransactionId(), e);
        }
    }

    public void save(Transaction transaction, String accountNumber, Connection conn) throws SQLException {
        String updateSql = "UPDATE transactions SET account_number = ?, type = ?, "
                + "amount = ?, time_stamp = ?, balance_after = ?, description = ? "
                + "WHERE transaction_id = ?";
        String insertSql = "INSERT INTO transactions (transaction_id, account_number, type, "
                + "amount, time_stamp, balance_after, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        int rowsUpdated;
        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
            updateStmt.setString(1, accountNumber);
            updateStmt.setString(2, transaction.getType().name());
            updateStmt.setDouble(3, transaction.getAmount());
            updateStmt.setTimestamp(4, Timestamp.valueOf(transaction.getTimestamp()));
            updateStmt.setDouble(5, transaction.getBalanceAfter());
            updateStmt.setString(6, transaction.getDescription());
            updateStmt.setString(7, transaction.getTransactionId());
            rowsUpdated = updateStmt.executeUpdate();
        }

        if (rowsUpdated == 0) {
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, transaction.getTransactionId());
                insertStmt.setString(2, accountNumber);
                insertStmt.setString(3, transaction.getType().name());
                insertStmt.setDouble(4, transaction.getAmount());
                insertStmt.setTimestamp(5, Timestamp.valueOf(transaction.getTimestamp()));
                insertStmt.setDouble(6, transaction.getBalanceAfter());
                insertStmt.setString(7, transaction.getDescription());
                insertStmt.executeUpdate();
            }
        }
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        String sql = "SELECT transaction_id, type, amount, time_stamp, balance_after, description "
                + "FROM transactions WHERE account_number = ? "
                + "ORDER BY time_stamp DESC, transaction_id DESC";
        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("transaction_id");
                    TransactionType type = TransactionType.valueOf(rs.getString("type"));
                    double amount = rs.getDouble("amount");
                    Timestamp ts = rs.getTimestamp("time_stamp");
                    LocalDateTime timestamp = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                    double balanceAfter = rs.getDouble("balance_after");
                    String description = rs.getString("description");
                    transactions.add(new Transaction(id, type, amount, balanceAfter, timestamp, description));
                }
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load transactions for account: " + accountNumber, e);
        }
    }
}