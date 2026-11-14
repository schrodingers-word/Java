package bank.integration;

import bank.controller.AccountController;
import bank.controller.LoginController;
import bank.controller.LoginResult;
import bank.controller.OperationResult;
import bank.dao.AccountDAO;
import bank.dao.CustomerDAO;
import bank.dao.DatabaseConnection;
import bank.domain.BusinessCustomer;
import bank.domain.ChequeAccount;
import bank.domain.Customer;
import bank.domain.IndividualCustomer;
import bank.domain.SavingsAccount;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BankingIntegrationTest {
    private LoginController loginController;
    private AccountController accountController;
    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;

    @BeforeEach
    void setUp() {
        DatabaseConnection.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        DatabaseConnection.initializeDatabase();
        accountDAO = new AccountDAO();
        customerDAO = new CustomerDAO(accountDAO);
        loginController = new LoginController(customerDAO, accountDAO);
        accountController = new AccountController();

        Customer ind = new IndividualCustomer("INT-CUST-1", "User", "Test", "Gaborone", "+267 71000001");
        ind.setCredentials("intuser", "secret123");
        customerDAO.save(ind);

        SavingsAccount acc = new SavingsAccount("INT-SAV-1", "Main");
        acc.deposit(1000.00);
        accountDAO.save(acc, ind.getCustomerId());

        Customer biz = new BusinessCustomer("INT-CUST-2", "Acme Corp", "BW99999", "CBD", "+267 3900001");
        biz.setCredentials("acmecorp", "corp123");
        customerDAO.save(biz);

        ChequeAccount chq = new ChequeAccount("INT-CHQ-1", "Main", "Acme Corp", "CBD");
        chq.deposit(2000.00);
        accountDAO.save(chq, biz.getCustomerId());
    }

    @AfterEach
    void tearDown() {
        DatabaseConnection.resetUrl();
    }

    @Test
    void endToEndIndividualAndBusinessAccountFlows() {
        LoginResult badLogin = loginController.login("intuser", "wrong");
        assertFalse(badLogin.isSuccess());
        assertEquals("Invalid credentials", badLogin.getMessage());

        LoginResult goodLogin = loginController.login("intuser", "secret123");
        assertTrue(goodLogin.isSuccess());
        assertEquals("User Test", goodLogin.getCustomer().getName());
        assertEquals("+267 71000001", goodLogin.getCustomer().getPhone());
        assertEquals(1, goodLogin.getCustomer().getAccounts().size());

        OperationResult unauthorized = accountController.deposit("INT-CUST-1", "INT-CHQ-1", 100.00);
        assertFalse(unauthorized.isSuccess());

        OperationResult dep = accountController.deposit("INT-CUST-1", "INT-SAV-1", 500.00);
        assertTrue(dep.isSuccess());
        assertEquals(1500.00, dep.getNewBalance(), 0.001);

        OperationResult wdSavings = accountController.withdraw("INT-CUST-1", "INT-SAV-1", 100.00);
        assertFalse(wdSavings.isSuccess());
        assertEquals(1500.00, wdSavings.getNewBalance(), 0.001);

        LoginResult bizLogin = loginController.login("acmecorp", "corp123");
        assertTrue(bizLogin.isSuccess());
        assertEquals("Acme Corp", bizLogin.getCustomer().getName());
        assertEquals(1, bizLogin.getCustomer().getAccounts().size());

        OperationResult wdCheque = accountController.withdraw("INT-CUST-2", "INT-CHQ-1", 400.00);
        assertTrue(wdCheque.isSuccess());
        assertEquals(1600.00, wdCheque.getNewBalance(), 0.001);
        assertFalse(accountController.getTransactionHistory("INT-CUST-2", "INT-CHQ-1").isEmpty());
    }
}
