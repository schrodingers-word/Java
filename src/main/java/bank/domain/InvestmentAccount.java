package bank.domain;

public class InvestmentAccount extends Account implements InterestBearing {
    private static final double INTEREST_RATE = 0.05;
    private static final double MIN_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(String accountNumber, String branch) {
        super(accountNumber, branch);
    }

    public InvestmentAccount(String accountNumber, String branch, double openingDeposit) {
        super(accountNumber, branch);
        if (openingDeposit < MIN_OPENING_DEPOSIT) {
            throw new IllegalArgumentException("Minimum opening deposit is BWP 500.00.");
        }
        credit(openingDeposit, TransactionType.DEPOSIT, "Opening Deposit");
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > getBalance()) {
            return false;
        }
        debit(amount);
        return true;
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public void payInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            credit(interest, TransactionType.INTEREST, "Monthly Interest");
        }
    }
}