package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.domain.Account;
import bank.domain.Customer;

import java.util.List;

public class LoginController {
    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;

    public LoginController() {
        this(new CustomerDAO(), new AccountDAO());
    }

    public LoginController(CustomerDAO customerDAO) {
        this(customerDAO, new AccountDAO());
    }

    public LoginController(CustomerDAO customerDAO, AccountDAO accountDAO) {
        this.customerDAO = customerDAO;
        this.accountDAO = accountDAO;
    }

    public LoginResult login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return new LoginResult(false, null, "Invalid credentials");
        }

        Customer customer = customerDAO.findByUsername(username.trim());
        if (customer == null) {
            return new LoginResult(false, null, "Invalid credentials");
        }

        if (!customer.verifyPassword(password)) {
            return new LoginResult(false, null, "Invalid credentials");
        }

        List<Account> accounts = accountDAO.findByCustomerId(customer.getCustomerId());
        for (Account account : accounts) {
            customer.addAccount(account);
        }

        return new LoginResult(true, customer, "Login successful");
    }
}