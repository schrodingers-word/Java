package bank.domain;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double INTEREST_RATE = 0.0005;

    public SavingsAccount(String accountNumber, String branch) {
        super(accountNumber, branch);
    }

    @Override
    public boolean withdraw(double amount) {
        return false;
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