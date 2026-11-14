package bank.dao;

import bank.domain.Account;
import bank.domain.BusinessCustomer;
import bank.domain.Customer;
import bank.domain.IndividualCustomer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CustomerDAO {
    private final AccountDAO accountDAO;

    public CustomerDAO() {
        this(new AccountDAO());
    }

    public CustomerDAO(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    public void save(Customer customer) {
        String sql = """
                MERGE INTO customers (customer_id, customer_type, first_name, surname, company_name, registration_number, address, phone, username, password_hash)
                KEY (customer_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getCustomerId());
            if (customer instanceof IndividualCustomer) {
                IndividualCustomer ind = (IndividualCustomer) customer;
                stmt.setString(2, "INDIVIDUAL");
                stmt.setString(3, ind.getFirstName());
                stmt.setString(4, ind.getSurname());
                stmt.setString(5, null);
                stmt.setString(6, null);
            } else if (customer instanceof BusinessCustomer) {
                BusinessCustomer biz = (BusinessCustomer) customer;
                stmt.setString(2, "BUSINESS");
                stmt.setString(3, null);
                stmt.setString(4, null);
                stmt.setString(5, biz.getCompanyName());
                stmt.setString(6, biz.getRegistrationNumber());
            } else {
                throw new IllegalArgumentException("Unknown customer type");
            }
            stmt.setString(7, customer.getAddress());
            stmt.setString(8, customer.getPhone());
            stmt.setString(9, customer.getUsername());
            stmt.setString(10, customer.getPasswordHash());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving customer", e);
        }
    }

    public Customer findByUsername(String username) {
        String sql = "SELECT * FROM customers WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding customer by username", e);
        }
        return null;
    }

    public Customer findById(String customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding customer by ID", e);
        }
        return null;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("customer_type");
        Customer customer;
        if ("BUSINESS".equals(type)) {
            customer = new BusinessCustomer(
                    rs.getString("customer_id"),
                    rs.getString("company_name"),
                    rs.getString("registration_number"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("username"),
                    rs.getString("password_hash")
            );
        } else {
            customer = new IndividualCustomer(
                    rs.getString("customer_id"),
                    rs.getString("first_name"),
                    rs.getString("surname"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("username"),
                    rs.getString("password_hash")
            );
        }
        List<Account> accounts = accountDAO.findByCustomerId(customer.getCustomerId());
        for (Account account : accounts) {
            customer.addAccount(account);
        }
        return customer;
    }
}