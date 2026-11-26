package bank.dao;

import bank.domain.Account;
import bank.domain.ChequeAccount;
import bank.domain.InvestmentAccount;
import bank.domain.SavingsAccount;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public void save(Account account, String customerId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            save(account, customerId, conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save account: " + account.getAccountNumber(), e);
        }
    }

    public void save(Account account, String customerId, Connection conn) throws SQLException {
        String updateSql = "UPDATE accounts SET customer_id = ?, account_type = ?, balance = ?, "
                + "branch = ?, date_opened = ?, employer_name = ?, employer_address = ? "
                + "WHERE account_number = ?";
        String insertSql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, "
                + "branch, date_opened, employer_name, employer_address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String accountType;
        String employerName = null;
        String employerAddress = null;

        if (account instanceof SavingsAccount) {
            accountType = "SAVINGS";
        } else if (account instanceof InvestmentAccount) {
            accountType = "INVESTMENT";
        } else if (account instanceof ChequeAccount cheque) {
            accountType = "CHEQUE";
            employerName = cheque.getEmployerName();
            employerAddress = cheque.getEmployerAddress();
        } else {
            throw new IllegalArgumentException("Unsupported account type");
        }

        int rowsUpdated;
        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
            updateStmt.setString(1, customerId);
            updateStmt.setString(2, accountType);
            updateStmt.setDouble(3, account.getBalance());
            updateStmt.setString(4, account.getBranch());
            updateStmt.setDate(5, Date.valueOf(account.getDateOpened()));
            updateStmt.setString(6, employerName);
            updateStmt.setString(7, employerAddress);
            updateStmt.setString(8, account.getAccountNumber());
            rowsUpdated = updateStmt.executeUpdate();
        }

        if (rowsUpdated == 0) {
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, account.getAccountNumber());
                insertStmt.setString(2, customerId);
                insertStmt.setString(3, accountType);
                insertStmt.setDouble(4, account.getBalance());
                insertStmt.setString(5, account.getBranch());
                insertStmt.setDate(6, Date.valueOf(account.getDateOpened()));
                insertStmt.setString(7, employerName);
                insertStmt.setString(8, employerAddress);
                insertStmt.executeUpdate();
            }
        }
    }

    public List<Account> findByCustomerId(String customerId) {
        String sql = "SELECT account_number, account_type, balance, branch, date_opened, "
                + "employer_name, employer_address FROM accounts WHERE customer_id = ? "
                + "ORDER BY account_number ASC";
        List<Account> accounts = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
            return accounts;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query accounts for customer: " + customerId, e);
        }
    }

    public Account findByAccountNumber(String accountNumber) {
        String sql = "SELECT account_number, account_type, balance, branch, date_opened, "
                + "employer_name, employer_address FROM accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query account: " + accountNumber, e);
        }
    }

    public String findCustomerIdByAccountNumber(String accountNumber) {
        String sql = "SELECT customer_id FROM accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("customer_id");
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to look up owner for account: " + accountNumber, e);
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        String accountNumber = rs.getString("account_number");
        String type = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        String branch = rs.getString("branch");
        Date sqlDate = rs.getDate("date_opened");
        LocalDate dateOpened = sqlDate != null ? sqlDate.toLocalDate() : LocalDate.now();

        Account account;
        if ("SAVINGS".equalsIgnoreCase(type)) {
            account = new SavingsAccount(accountNumber, branch);
        } else if ("INVESTMENT".equalsIgnoreCase(type)) {
            account = new InvestmentAccount(accountNumber, branch);
        } else if ("CHEQUE".equalsIgnoreCase(type)) {
            account = new ChequeAccount(
                    accountNumber,
                    branch,
                    rs.getString("employer_name"),
                    rs.getString("employer_address")
            );
        } else {
            throw new SQLException("Unknown account_type in database: " + type);
        }

        account.restoreState(balance, dateOpened);
        return account;
    }
}