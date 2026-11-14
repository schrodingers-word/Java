package bank.controller;

import bank.domain.Customer;

public class LoginResult {
    private final boolean success;
    private final Customer customer;
    private final String message;

    public LoginResult(boolean success, Customer customer, String message) {
        this.success = success;
        this.customer = customer;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getMessage() {
        return message;
    }
}