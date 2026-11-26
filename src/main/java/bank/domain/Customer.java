package bank.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Customer {
    private final String customerId;
    private String address;
    private String phone;
    private String username;
    private String passwordHash;
    private final List<Account> accounts;

    protected Customer(String customerId, String address, String phone) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        this.customerId = customerId;
        this.address = address;
        this.phone = phone;
        this.accounts = new ArrayList<>();
    }

    protected Customer(String customerId, String address, String phone, String username, String passwordHash) {
        this(customerId, address, phone);
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public abstract String getName();

    public void setCredentials(String username, String plainPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        this.username = username.trim();
        this.passwordHash = hashPassword(plainPassword);
    }

    public boolean verifyPassword(String plainPassword) {
        if (plainPassword == null || this.passwordHash == null) {
            return false;
        }
        return this.passwordHash.equals(hashPassword(plainPassword));
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    public void addAccount(Account account) {
        if (account != null) {
            this.accounts.add(account);
        }
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }
}