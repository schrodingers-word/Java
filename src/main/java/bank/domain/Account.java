package bank.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private final String accountNumber;
    private double balance;
    private final String branch;
    private LocalDate dateOpened;
    private final List<Transaction> transactions;

    public Account(String accountNumber, String branch) {
        this.accountNumber = accountNumber;
        this.branch = branch;
        this.balance = 0.0;
        this.dateOpened = LocalDate.now();
        this.transactions = new ArrayList<>();
    }

    public void deposit(double amount) {
        deposit(amount, "Deposit");
    }

    public void deposit(double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        credit(amount, TransactionType.DEPOSIT, description);
    }

    public abstract boolean withdraw(double amount);

    protected void credit(double amount) {
        credit(amount, TransactionType.DEPOSIT, "Credit");
    }

    protected void credit(double amount, TransactionType type, String description) {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Credit amount must be a valid positive number.");
        }
        this.balance += amount;
        this.transactions.add(new Transaction(type, amount, this.balance, description));
    }

    protected void debit(double amount) {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Debit amount must be a valid positive number.");
        }
        if (amount > this.balance) {
            throw new IllegalStateException("Insufficient funds.");
        }
        this.balance -= amount;
        this.transactions.add(new Transaction(TransactionType.WITHDRAWAL, amount, this.balance, "Withdrawal"));
    }

    public void restoreState(double balance, LocalDate dateOpened) {
        this.balance = balance;
        this.dateOpened = dateOpened;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getBranch() {
        return branch;
    }

    public LocalDate getDateOpened() {
        return dateOpened;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
}