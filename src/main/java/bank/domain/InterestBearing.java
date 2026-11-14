package bank.domain;

public interface InterestBearing {
    double getInterestRate();
    double calculateInterest();
    void payInterest();
}
