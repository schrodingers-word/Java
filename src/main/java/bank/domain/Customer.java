package bank.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

public abstract class Customer {
    private final String customerId;
    private final String address;
    private String phone;
    private String username;
    private String passwordHash;
    private final List<Account> accounts;

    public Customer(String customerId, String address, String phone) {
        this.customerId = customerId;
        this.address = address;
        this.phone = phone;
        this.accounts = new ArrayList<>();
    }

    public Customer(String customerId, String address, String phone, String username, String passwordHash) {
        this.customerId = customerId;
        this.address = address;
        this.phone = phone;
        this.username = username;
        this.passwordHash = passwordHash;
        this.accounts = new ArrayList<>();
    }

    public abstract String getName();

    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }
        this.accounts.add(account);
    }

    public List<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getAddress() {
        return address;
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

    public void setCredentials(String username, String plainPassword) {
        this.username = username;
        this.passwordHash = hashPassword(plainPassword);
    }

    public boolean verifyPassword(String password) {
        if (password == null || this.passwordHash == null) {
            return false;
        }
        return this.passwordHash.equals(hashPassword(password));
    }

    public static String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }
}