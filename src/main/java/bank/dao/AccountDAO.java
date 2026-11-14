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
            save(conn, account, customerId);
        } catch (SQLException e) {
            throw new RuntimeException("Error saving account", e);
        }
    }

    public void save(Connection conn, Account account, String customerId) throws SQLException {
        String sql = """
                MERGE INTO accounts (account_number, customer_id, account_type, branch, balance, date_opened, employer_name, employer_address)
                KEY (account_number)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, account.getAccountNumber());
            stmt.setString(2, customerId);
            stmt.setString(3, getAccountType(account));
            stmt.setString(4, account.getBranch());
            stmt.setDouble(5, account.getBalance());
            stmt.setDate(6, Date.valueOf(account.getDateOpened()));
            if (account instanceof ChequeAccount) {
                ChequeAccount cheque = (ChequeAccount) account;
                stmt.setString(7, cheque.getEmployerName());
                stmt.setString(8, cheque.getEmployerAddress());
            } else {
                stmt.setString(7, null);
                stmt.setString(8, null);
            }
            stmt.executeUpdate();
        }
    }

    public void update(Account account) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            update(conn, account);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating account", e);
        }
    }

    public void update(Connection conn, Account account) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, account.getBalance());
            stmt.setString(2, account.getAccountNumber());
            stmt.executeUpdate();
        }
    }

    public Account findByNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding account", e);
        }
        return null;
    }

    public String findOwnerIdByAccountNumber(String accountNumber) {
        String sql = "SELECT customer_id FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("customer_id");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding account owner", e);
        }
        return null;
    }

    public List<Account> findByCustomerId(String customerId) {
        String sql = "SELECT * FROM accounts WHERE customer_id = ?";
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding customer accounts", e);
        }
        return accounts;
    }

    private String getAccountType(Account account) {
        if (account instanceof SavingsAccount) return "SAVINGS";
        if (account instanceof InvestmentAccount) return "INVESTMENT";
        if (account instanceof ChequeAccount) return "CHEQUE";
        throw new IllegalArgumentException("Unknown account type");
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        String accountNumber = rs.getString("account_number");
        String type = rs.getString("account_type");
        String branch = rs.getString("branch");
        double balance = rs.getDouble("balance");
        LocalDate dateOpened = rs.getDate("date_opened").toLocalDate();

        Account account;
        if ("SAVINGS".equals(type)) {
            account = new SavingsAccount(accountNumber, branch);
        } else if ("INVESTMENT".equals(type)) {
            account = new InvestmentAccount(accountNumber, branch);
        } else if ("CHEQUE".equals(type)) {
            account = new ChequeAccount(
                    accountNumber,
                    branch,
                    rs.getString("employer_name"),
                    rs.getString("employer_address")
            );
        } else {
            throw new IllegalStateException("Unexpected account type: " + type);
        }
        account.restoreState(balance, dateOpened);
        return account;
    }
}
