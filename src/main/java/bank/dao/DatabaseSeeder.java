package bank.dao;

import bank.domain.Account;
import bank.domain.BusinessCustomer;
import bank.domain.ChequeAccount;
import bank.domain.Customer;
import bank.domain.IndividualCustomer;
import bank.domain.InvestmentAccount;
import bank.domain.SavingsAccount;
import bank.domain.Transaction;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSeeder {

    public static void seedIfEmpty() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM customers")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check if database is empty", e);
        }

        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        Customer c1 = new IndividualCustomer("CUST-01", "Pako", "Mojuta", "Phakalane, Gaborone", "+267 71724214");
        c1.setCredentials("pmojuta", "pass123");
        customerDAO.save(c1);

        Customer c2 = new IndividualCustomer("CUST-02", "Candice", "Bafana", "Extension 9, Gaborone", "+267 72345678");
        c2.setCredentials("cbafana", "pass123");
        customerDAO.save(c2);

        Customer c3 = new BusinessCustomer("CUST-03", "Kalahari Tech (Pty) Ltd", "BW0000123456", "CBD, Gaborone", "+267 3912345");
        c3.setCredentials("kalahari", "pass123");
        customerDAO.save(c3);

        Customer c4 = new BusinessCustomer("CUST-04", "Okavango Logistics (Pty) Ltd", "BW0000654321", "Commerce Park, Gaborone", "+267 3954321");
        c4.setCredentials("okavango", "pass123");
        customerDAO.save(c4);

        SavingsAccount a1 = new SavingsAccount("SAV-1001", "Gaborone Main");
        a1.deposit(2500.00, "Initial Savings");
        saveAccountWithTransactions(a1, c1.getCustomerId(), accountDAO, transactionDAO);

        InvestmentAccount a2 = new InvestmentAccount("INV-1002", "Phakalane", 5000.00);
        saveAccountWithTransactions(a2, c1.getCustomerId(), accountDAO, transactionDAO);

        ChequeAccount a3 = new ChequeAccount("CHQ-1003", "Gaborone Main", "Botswana Accountancy College", "Plot 50671, Fairgrounds");
        a3.deposit(4200.00, "Salary Deposit");
        saveAccountWithTransactions(a3, c1.getCustomerId(), accountDAO, transactionDAO);

        SavingsAccount a4 = new SavingsAccount("SAV-2001", "Airport Junction");
        a4.deposit(1500.00, "Opening Deposit");
        saveAccountWithTransactions(a4, c2.getCustomerId(), accountDAO, transactionDAO);

        ChequeAccount a5 = new ChequeAccount("CHQ-2002", "Airport Junction", "First National Bank", "CBD, Gaborone");
        a5.deposit(6800.00, "Salary Deposit");
        saveAccountWithTransactions(a5, c2.getCustomerId(), accountDAO, transactionDAO);

        InvestmentAccount a6 = new InvestmentAccount("INV-2003", "Airport Junction", 3000.00);
        saveAccountWithTransactions(a6, c2.getCustomerId(), accountDAO, transactionDAO);

        InvestmentAccount a7 = new InvestmentAccount("INV-3001", "Gaborone Main", 12000.00);
        saveAccountWithTransactions(a7, c3.getCustomerId(), accountDAO, transactionDAO);

        ChequeAccount a8 = new ChequeAccount("CHQ-3002", "Gaborone Main", "Kalahari Tech (Pty) Ltd", "CBD, Gaborone");
        a8.deposit(25000.00, "Operating Float");
        saveAccountWithTransactions(a8, c3.getCustomerId(), accountDAO, transactionDAO);

        SavingsAccount a9 = new SavingsAccount("SAV-4001", "Game City");
        a9.deposit(9500.00, "Reserve Fund");
        saveAccountWithTransactions(a9, c4.getCustomerId(), accountDAO, transactionDAO);

        ChequeAccount a10 = new ChequeAccount("CHQ-4002", "Game City", "Okavango Logistics (Pty) Ltd", "Commerce Park, Gaborone");
        a10.deposit(18400.00, "Fleet Account Deposit");
        saveAccountWithTransactions(a10, c4.getCustomerId(), accountDAO, transactionDAO);
    }

    private static void saveAccountWithTransactions(Account account, String customerId,
                                                    AccountDAO accountDAO, TransactionDAO transactionDAO) {
        accountDAO.save(account, customerId);
        for (Transaction tx : account.getTransactions()) {
            transactionDAO.save(tx, account.getAccountNumber());
        }
    }

    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();
        seedIfEmpty();
        CustomerDAO customerDAO = new CustomerDAO();
        TransactionDAO transactionDAO = new TransactionDAO();
        Customer customer = customerDAO.findById("CUST-01");
        if (customer != null) {
            System.out.println(customer.getName() + " (" + customer.getPhone() + ") | Accounts: " + customer.getAccounts().size());
            for (Account acc : customer.getAccounts()) {
                System.out.println("  " + acc.getAccountNumber() + " | BWP " + acc.getBalance());
                for (Transaction tx : transactionDAO.findByAccountNumber(acc.getAccountNumber())) {
                    System.out.println("    " + tx);
                }
            }
        }
    }
}