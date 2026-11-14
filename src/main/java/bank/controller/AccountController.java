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

import java.sql.Connection;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class AccountController {
    private static final double MAX_AMOUNT = 1_000_000_000.0;
    private static final String BAD_AMOUNT_MESSAGE =
            "Enter a valid amount: greater than zero, at most 2 decimal places";

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final Random random = new Random();

    public AccountController() {
        this(new AccountDAO(), new TransactionDAO());
    }

    public AccountController(AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    public OperationResult deposit(String customerId, String accountNumber, double amount) {
        if (!isValidAmount(amount)) {
            return new OperationResult(false, 0.0, BAD_AMOUNT_MESSAGE);
        }

        Account account = accountDAO.findByNumber(accountNumber);
        if (account == null) {
            return new OperationResult(false, 0.0, "Account not found");
        }
        if (!isOwnedBy(customerId, accountNumber)) {
            return new OperationResult(false, 0.0, "Access denied: account belongs to another customer");
        }

        account.deposit(amount);
        List<Transaction> transactions = account.getTransactions();
        Transaction latest = transactions.get(transactions.size() - 1);

        persistAtomically(account, latest);
        return new OperationResult(true, account.getBalance(), "Deposit successful");
    }

    public OperationResult withdraw(String customerId, String accountNumber, double amount) {
        if (!isValidAmount(amount)) {
            return new OperationResult(false, 0.0, BAD_AMOUNT_MESSAGE);
        }

        Account account = accountDAO.findByNumber(accountNumber);
        if (account == null) {
            return new OperationResult(false, 0.0, "Account not found");
        }
        if (!isOwnedBy(customerId, accountNumber)) {
            return new OperationResult(false, 0.0, "Access denied: account belongs to another customer");
        }

        boolean withdrawn = account.withdraw(amount);
        if (!withdrawn) {
            return new OperationResult(false, account.getBalance(),
                    "Withdrawal refused: savings account or insufficient funds");
        }

        List<Transaction> transactions = account.getTransactions();
        Transaction latest = transactions.get(transactions.size() - 1);

        persistAtomically(account, latest);
        return new OperationResult(true, account.getBalance(), "Withdrawal successful");
    }

    public OperationResult payMonthlyInterest(String customerId, String accountNumber) {
        Account account = accountDAO.findByNumber(accountNumber);
        if (account == null) {
            return new OperationResult(false, 0.0, "Account not found");
        }
        if (!isOwnedBy(customerId, accountNumber)) {
            return new OperationResult(false, 0.0, "Access denied: account belongs to another customer");
        }
        if (!(account instanceof InterestBearing)) {
            return new OperationResult(false, account.getBalance(), "Account does not earn interest");
        }

        InterestBearing interestBearing = (InterestBearing) account;
        int beforeCount = account.getTransactions().size();
        interestBearing.payInterest();
        List<Transaction> transactions = account.getTransactions();

        if (transactions.size() == beforeCount) {
            return new OperationResult(true, account.getBalance(), "No interest paid (zero balance)");
        }

        Transaction latest = transactions.get(transactions.size() - 1);
        persistAtomically(account, latest);
        return new OperationResult(true, account.getBalance(), "Monthly interest credited");
    }

    /**
     * Opens a new account for a logged-in customer.
     * accountType is "SAVINGS", "INVESTMENT" or "CHEQUE" (any letter case).
     * employerName and employerAddress are only used for CHEQUE accounts.
     * The account row and its opening-deposit transaction are saved together or not at all.
     */
    public OperationResult openAccount(String customerId, String accountType, String branch,
                                       double openingDeposit, String employerName, String employerAddress) {
        if (isBlank(customerId)) {
            return new OperationResult(false, 0.0, "You must be logged in to open an account");
        }
        if (isBlank(accountType)) {
            return new OperationResult(false, 0.0, "Choose an account type");
        }
        if (isBlank(branch)) {
            return new OperationResult(false, 0.0, "Branch is required");
        }
        if (Double.isNaN(openingDeposit) || Double.isInfinite(openingDeposit)
                || openingDeposit < 0 || openingDeposit > MAX_AMOUNT || hasMoreThanTwoDecimals(openingDeposit)) {
            return new OperationResult(false, 0.0,
                    "Opening deposit must be zero or more, with at most 2 decimal places");
        }

        String type = accountType.trim().toUpperCase();
        if (!type.equals("SAVINGS") && !type.equals("INVESTMENT") && !type.equals("CHEQUE")) {
            return new OperationResult(false, 0.0, "Unknown account type");
        }
        if (type.equals("CHEQUE") && (isBlank(employerName) || isBlank(employerAddress))) {
            return new OperationResult(false, 0.0, "Cheque accounts need the employer's name and address");
        }

        String accountNumber = generateAccountNumber(type);
        String cleanBranch = branch.trim();
        Account account;
        try {
            if (type.equals("SAVINGS")) {
                account = new SavingsAccount(accountNumber, cleanBranch);
                if (openingDeposit > 0) {
                    account.deposit(openingDeposit, "Opening Deposit");
                }
            } else if (type.equals("INVESTMENT")) {
                // The InvestmentAccount constructor enforces the BWP 500.00 minimum.
                account = new InvestmentAccount(accountNumber, cleanBranch, openingDeposit);
            } else {
                account = new ChequeAccount(accountNumber, cleanBranch, employerName.trim(), employerAddress.trim());
                if (openingDeposit > 0) {
                    account.deposit(openingDeposit, "Opening Deposit");
                }
            }
        } catch (IllegalArgumentException e) {
            return new OperationResult(false, 0.0, e.getMessage());
        }

        persistNewAccountAtomically(account, customerId);
        return new OperationResult(true, account.getBalance(), "Account " + accountNumber + " opened");
    }

    public List<Account> getCustomerAccounts(String customerId) {
        return accountDAO.findByCustomerId(customerId);
    }

    public List<Transaction> getTransactionHistory(String customerId, String accountNumber) {
        if (!isOwnedBy(customerId, accountNumber)) {
            return Collections.emptyList();
        }
        return transactionDAO.findByAccountNumber(accountNumber);
    }

    private boolean isOwnedBy(String customerId, String accountNumber) {
        if (customerId == null || accountNumber == null) {
            return false;
        }
        String ownerId = accountDAO.findOwnerIdByAccountNumber(accountNumber);
        return customerId.equals(ownerId);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static boolean isValidAmount(double amount) {
        return !Double.isNaN(amount)
                && !Double.isInfinite(amount)
                && amount > 0
                && amount <= MAX_AMOUNT
                && !hasMoreThanTwoDecimals(amount);
    }

    private static boolean hasMoreThanTwoDecimals(double amount) {
        double cents = amount * 100;
        return Math.abs(cents - Math.round(cents)) > 1e-6;
    }

    private String generateAccountNumber(String type) {
        String prefix = type.substring(0, 3);
        if (type.equals("CHEQUE")) {
            prefix = "CHQ";
        }
        String number;
        do {
            number = prefix + "-" + (1000 + random.nextInt(9000));
        } while (accountDAO.findByNumber(number) != null);
        return number;
    }

    private void persistAtomically(Account account, Transaction transaction) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                accountDAO.update(conn, account);
                transactionDAO.save(conn, transaction, account.getAccountNumber());
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw new RuntimeException("Transaction failed and was rolled back", e);
        }
    }

    private void persistNewAccountAtomically(Account account, String customerId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                accountDAO.save(conn, account, customerId);
                for (Transaction transaction : account.getTransactions()) {
                    transactionDAO.save(conn, transaction, account.getAccountNumber());
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw new RuntimeException("Opening the account failed and was rolled back", e);
        }
    }
}
