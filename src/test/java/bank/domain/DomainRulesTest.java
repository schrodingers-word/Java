package bank.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DomainRulesTest {

    @Test
    void savingsWithdrawalIsAlwaysRefused() {
        SavingsAccount savings = new SavingsAccount("SAV-001", "Gaborone Main");
        savings.deposit(1000.00);

        boolean result = savings.withdraw(100.00);

        assertFalse(result);
        assertEquals(1000.00, savings.getBalance(), 0.001);
    }

    @Test
    void investmentMinimumDepositEnforced() {
        assertThrows(IllegalArgumentException.class, () ->
                new InvestmentAccount("INV-001", "Gaborone Main", 499.99));

        InvestmentAccount valid = new InvestmentAccount("INV-002", "Gaborone Main", 500.00);
        assertEquals(500.00, valid.getBalance(), 0.001);
    }

    @Test
    void overdraftRefusedOnChequeAndInvestment() {
        ChequeAccount cheque = new ChequeAccount("CHQ-001", "Phakalane", "Acme Corp", "Plot 123");
        cheque.deposit(300.00);
        assertFalse(cheque.withdraw(300.01));
        assertEquals(300.00, cheque.getBalance(), 0.001);

        InvestmentAccount investment = new InvestmentAccount("INV-003", "Phakalane", 500.00);
        assertFalse(investment.withdraw(600.00));
        assertEquals(500.00, investment.getBalance(), 0.001);
    }

    @Test
    void interestCalculatedAndPaidCorrectly() {
        SavingsAccount savings = new SavingsAccount("SAV-002", "Main");
        savings.deposit(10000.00);
        assertEquals(5.00, savings.calculateInterest(), 0.001);
        savings.payInterest();
        assertEquals(10005.00, savings.getBalance(), 0.001);

        InvestmentAccount investment = new InvestmentAccount("INV-004", "Main", 1000.00);
        assertEquals(50.00, investment.calculateInterest(), 0.001);
        investment.payInterest();
        assertEquals(1050.00, investment.getBalance(), 0.001);
    }

    @Test
    void negativeOrZeroDepositRejected() {
        SavingsAccount savings = new SavingsAccount("SAV-004", "Main");
        assertThrows(IllegalArgumentException.class, () -> savings.deposit(-50.00));
        assertThrows(IllegalArgumentException.class, () -> savings.deposit(0.00));
        assertEquals(0.0, savings.getBalance(), 0.001);
    }

    @Test
    void depositCreatesTransactionRecord() {
        ChequeAccount cheque = new ChequeAccount("CHQ-002", "Main", "Acme Corp", "CBD");
        cheque.deposit(750.00, "Paycheck");

        assertEquals(1, cheque.getTransactions().size());
        Transaction tx = cheque.getTransactions().get(0);
        assertEquals(TransactionType.DEPOSIT, tx.getType());
        assertEquals(750.00, tx.getAmount(), 0.001);
        assertEquals(750.00, tx.getBalanceAfter(), 0.001);
        assertEquals("Paycheck", tx.getDescription());
        assertNotNull(tx.getTransactionId());
        assertNotNull(tx.getTimestamp());
    }

    @Test
    void interestSkippedAtZeroBalance() {
        SavingsAccount emptySavings = new SavingsAccount("SAV-005", "Main");
        emptySavings.payInterest();

        assertEquals(0.0, emptySavings.getBalance(), 0.001);
        assertEquals(0, emptySavings.getTransactions().size());
    }

    @Test
    void customersHoldAccountsAndVerifyPassword() {
        Customer individual = new IndividualCustomer("CUST-01", "Pako", "Mojuta", "Phakalane", "+267 71724214");
        individual.setCredentials("pmojuta", "Secret123!");
        individual.addAccount(new SavingsAccount("SAV-003", "Main"));

        assertEquals("Pako Mojuta", individual.getName());
        assertEquals("+267 71724214", individual.getPhone());
        assertEquals(1, individual.getAccounts().size());
        assertTrue(individual.verifyPassword("Secret123!"));
        assertFalse(individual.verifyPassword("WrongPass"));

        Customer business = new BusinessCustomer("CUST-02", "Kalahari Tech", "BW00123", "CBD", "+267 3912345");
        business.setCredentials("kalahari", "CorpPass1!");
        assertEquals("Kalahari Tech", business.getName());
        assertEquals("+267 3912345", business.getPhone());
        assertTrue(business.verifyPassword("CorpPass1!"));
    }
}