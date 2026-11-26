package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.DatabaseConnection;
import bank.dao.TransactionDAO;
import bank.domain.Account;
import bank.domain.ChequeAccount;
import bank.domain.InterestBearing;
import bank.domain.InvestmentAccount;
import bank.domain.SavingsAccount;
import bank.domain.Transaction;
import bank.domain.TransactionType;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public class AccountController {
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AccountController() {
        this(new AccountDAO(), new TransactionDAO());
    }

    public AccountController(AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public OperationResult openAccount(String customerId, String accountType, String branch,
                                       double initialDeposit, String employerName, String employerAddress) {
        if (isBlank(accountType)) {
            return new OperationResult(false, 0.0, "Account type is required");
        }
        String normalized = accountType.trim().toUpperCase();
        if ("SAVINGS".equals(normalized)) {
            return openSavingsAccount(customerId, branch, initialDeposit);
        }
        if ("INVESTMENT".equals(normalized)) {
            return openInvestmentAccount(customerId, branch, initialDeposit);
        }
        if ("CHEQUE".equals(normalized)) {
            return openChequeAccount(customerId, branch, employerName, employerAddress, initialDeposit);
        }
        return new OperationResult(false, 0.0, "Unsupported account type: " + accountType);
    }

    public OperationResult openSavingsAccount(String customerId, String branch, double initialDeposit) {
        if (isBlank(customerId)) {
            return new OperationResult(false, 0.0, "You must be logged in to open an account");
        }
        if (isBlank(branch)) {
            return new OperationResult(false, 0.0, "Branch name is required");
        }
        if (!(initialDeposit >= 0) || Double.isInfinite(initialDeposit)) {
            return new OperationResult(false, 0.0, "Initial deposit cannot be negative");
        }

        String accountNumber = generateAccountNumber("SAV");
        SavingsAccount account = new SavingsAccount(accountNumber, branch.trim());
        if (initialDeposit > 0) {
            account.deposit(initialDeposit, "Opening Deposit");
        }

        persistAtomically(account, customerId, true);
        return new OperationResult(true, account.getBalance(), "Opened Savings Account " + accountNumber);
    }

    public OperationResult openInvestmentAccount(String customerId, String branch, double openingDeposit) {
        if (isBlank(customerId)) {
            return new OperationResult(false, 0.0, "You must be logged in to open an account");
        }
        if (isBlank(branch)) {
            return new OperationResult(false, 0.0, "Branch name is required");
        }

        String accountNumber = generateAccountNumber("INV");
        final InvestmentAccount account;
        try {
            account = new InvestmentAccount(accountNumber, branch.trim(), openingDeposit);
        } catch (IllegalArgumentException e) {
            return new OperationResult(false, 0.0, e.getMessage());
        }

        persistAtomically(account, customerId, true);
        return new OperationResult(true, account.getBalance(), "Opened Investment Account " + accountNumber);
    }

    public OperationResult openChequeAccount(String customerId, String branch, String employerName,
                                             String employerAddress, double initialDeposit) {
        if (isBlank(customerId)) {
            return new OperationResult(false, 0.0, "You must be logged in to open an account");
        }
        if (isBlank(branch)) {
            return new OperationResult(false, 0.0, "Branch name is required");
        }
        if (isBlank(employerName) || isBlank(employerAddress)) {
            return new OperationResult(false, 0.0, "Employer name and employer address are required for a Cheque Account");
        }
        if (!(initialDeposit >= 0) || Double.isInfinite(initialDeposit)) {
            return new OperationResult(false, 0.0, "Initial deposit cannot be negative");
        }

        String accountNumber = generateAccountNumber("CHQ");
        ChequeAccount account = new ChequeAccount(accountNumber, branch.trim(), employerName.trim(), employerAddress.trim());
        if (initialDeposit > 0) {
            account.deposit(initialDeposit, "Opening Deposit");
        }

        persistAtomically(account, customerId, true);
        return new OperationResult(true, account.getBalance(), "Opened Cheque Account " + accountNumber);
    }

    public OperationResult deposit(String customerId, String accountNumber, double amount) {
        Account account = findOwnedAccount(customerId, accountNumber);
        if (account == null) {
            return new OperationResult(false, 0.0, "Unauthorized: account does not belong to the logged-in customer");
        }
        if (!(amount > 0) || Double.isInfinite(amount)) {
            return new OperationResult(false, account.getBalance(), "Deposit amount must be greater than zero");
        }

        try {
            account.deposit(amount, "Cash Deposit");
        } catch (IllegalArgumentException e) {
            return new OperationResult(false, account.getBalance(), e.getMessage());
        }

        persistAtomically(account, customerId, false);
        return new OperationResult(true, account.getBalance(), String.format("Deposited BWP %.2f", amount));
    }

    public OperationResult withdraw(String customerId, String accountNumber, double amount) {
        Account account = findOwnedAccount(customerId, accountNumber);
        if (account == null) {
            return new OperationResult(false, 0.0, "Unauthorized: account does not belong to the logged-in customer");
        }
        if (!(amount > 0) || Double.isInfinite(amount)) {
            return new OperationResult(false, account.getBalance(), "Withdrawal amount must be greater than zero");
        }
        if (account instanceof SavingsAccount) {
            return new OperationResult(false, account.getBalance(), "Withdrawals are not permitted from a Savings Account");
        }

        boolean success = account.withdraw(amount);
        if (!success) {
            return new OperationResult(false, account.getBalance(), "Insufficient funds for withdrawal");
        }

        persistAtomically(account, customerId, false);
        return new OperationResult(true, account.getBalance(), String.format("Withdrew BWP %.2f", amount));
    }

    public OperationResult payMonthlyInterest(String customerId, String accountNumber) {
        Account account = findOwnedAccount(customerId, accountNumber);
        if (account == null) {
            return new OperationResult(false, 0.0, "Unauthorized: account does not belong to the logged-in customer");
        }
        if (!(account instanceof InterestBearing)) {
            return new OperationResult(false, account.getBalance(), "This account type does not earn monthly interest");
        }

        YearMonth currentMonth = YearMonth.now();
        List<Transaction> history = transactionDAO.findByAccountNumber(accountNumber);
        for (Transaction tx : history) {
            if (tx.getType() == TransactionType.INTEREST
                    && tx.getTimestamp() != null
                    && YearMonth.from(tx.getTimestamp()).equals(currentMonth)) {
                return new OperationResult(
                        false,
                        account.getBalance(),
                        "Monthly interest has already been paid for " + currentMonth
                );
            }
        }

        InterestBearing bearing = (InterestBearing) account;
        double interest = bearing.calculateInterest();
        if (interest <= 0) {
            return new OperationResult(false, account.getBalance(), "No interest accrued (zero balance)");
        }
        bearing.payInterest();

        persistAtomically(account, customerId, false);
        return new OperationResult(true, account.getBalance(), String.format("Monthly interest of BWP %.2f credited", interest));
    }

    public OperationResult applyMonthlyInterest(String customerId, String accountNumber) {
        return payMonthlyInterest(customerId, accountNumber);
    }

    public List<Account> getCustomerAccounts(String customerId) {
        if (isBlank(customerId)) {
            return List.of();
        }
        return accountDAO.findByCustomerId(customerId);
    }

    public List<Account> getAccountsForCustomer(String customerId) {
        return getCustomerAccounts(customerId);
    }

    public List<Transaction> getTransactionHistory(String customerId, String accountNumber) {
        if (findOwnedAccount(customerId, accountNumber) == null) {
            return List.of();
        }
        return transactionDAO.findByAccountNumber(accountNumber);
    }

    private Account findOwnedAccount(String customerId, String accountNumber) {
        if (isBlank(customerId) || isBlank(accountNumber)) {
            return null;
        }
        for (Account account : accountDAO.findByCustomerId(customerId)) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }

    private void persistAtomically(Account account, String customerId, boolean saveAllTransactions) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                accountDAO.save(account, customerId, conn);
                List<Transaction> transactions = account.getTransactions();
                if (saveAllTransactions) {
                    for (Transaction tx : transactions) {
                        transactionDAO.save(tx, account.getAccountNumber(), conn);
                    }
                } else if (!transactions.isEmpty()) {
                    transactionDAO.save(transactions.get(transactions.size() - 1), account.getAccountNumber(), conn);
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw new RuntimeException("Database transaction failed", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database connection error", e);
        }
    }

    private static String generateAccountNumber(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}