package bank.dao;

import bank.domain.Account;
import bank.domain.BusinessCustomer;
import bank.domain.Customer;
import bank.domain.IndividualCustomer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {
    private final AccountDAO accountDAO;

    public CustomerDAO() {
        this(new AccountDAO());
    }

    public CustomerDAO(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    public void save(Customer customer) {
        String updateSql = "UPDATE customers SET customer_type = ?, first_name = ?, surname = ?, "
                + "company_name = ?, registration_number = ?, address = ?, phone = ?, "
                + "username = ?, password_hash = ? WHERE customer_id = ?";
        String insertSql = "INSERT INTO customers (customer_id, customer_type, first_name, surname, "
                + "company_name, registration_number, address, phone, username, password_hash) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String customerType;
        String firstName = null;
        String surname = null;
        String companyName = null;
        String registrationNumber = null;

        if (customer instanceof IndividualCustomer individual) {
            customerType = "INDIVIDUAL";
            firstName = individual.getFirstName();
            surname = individual.getSurname();
        } else if (customer instanceof BusinessCustomer business) {
            customerType = "BUSINESS";
            companyName = business.getCompanyName();
            registrationNumber = business.getRegistrationNumber();
        } else {
            throw new IllegalArgumentException("Unsupported customer type");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            int rowsUpdated;
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, customerType);
                updateStmt.setString(2, firstName);
                updateStmt.setString(3, surname);
                updateStmt.setString(4, companyName);
                updateStmt.setString(5, registrationNumber);
                updateStmt.setString(6, customer.getAddress());
                updateStmt.setString(7, customer.getPhone());
                updateStmt.setString(8, customer.getUsername());
                updateStmt.setString(9, customer.getPasswordHash());
                updateStmt.setString(10, customer.getCustomerId());
                rowsUpdated = updateStmt.executeUpdate();
            }

            if (rowsUpdated == 0) {
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, customer.getCustomerId());
                    insertStmt.setString(2, customerType);
                    insertStmt.setString(3, firstName);
                    insertStmt.setString(4, surname);
                    insertStmt.setString(5, companyName);
                    insertStmt.setString(6, registrationNumber);
                    insertStmt.setString(7, customer.getAddress());
                    insertStmt.setString(8, customer.getPhone());
                    insertStmt.setString(9, customer.getUsername());
                    insertStmt.setString(10, customer.getPasswordHash());
                    insertStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save customer: " + customer.getCustomerId(), e);
        }
    }

    public Customer findByUsername(String username) {
        String sql = "SELECT customer_id, customer_type, first_name, surname, company_name, "
                + "registration_number, address, phone, username, password_hash "
                + "FROM customers WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query customer by username: " + username, e);
        }
    }

    public Customer findById(String customerId) {
        String sql = "SELECT customer_id, customer_type, first_name, surname, company_name, "
                + "registration_number, address, phone, username, password_hash "
                + "FROM customers WHERE customer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Customer customer = mapRow(rs);
                    for (Account account : accountDAO.findByCustomerId(customerId)) {
                        customer.addAccount(account);
                    }
                    return customer;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query customer by ID: " + customerId, e);
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        String customerId = rs.getString("customer_id");
        String type = rs.getString("customer_type");
        String address = rs.getString("address");
        String phone = rs.getString("phone");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");

        if ("INDIVIDUAL".equalsIgnoreCase(type)) {
            return new IndividualCustomer(
                    customerId,
                    rs.getString("first_name"),
                    rs.getString("surname"),
                    address,
                    phone,
                    username,
                    passwordHash
            );
        } else if ("BUSINESS".equalsIgnoreCase(type)) {
            return new BusinessCustomer(
                    customerId,
                    rs.getString("company_name"),
                    rs.getString("registration_number"),
                    address,
                    phone,
                    username,
                    passwordHash
            );
        }
        throw new SQLException("Unknown customer_type in database: " + type);
    }
}