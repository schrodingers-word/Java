package bank.controller;

public class OperationResult {
    private final boolean success;
    private final double newBalance;
    private final String message;

    public OperationResult(boolean success, double newBalance, String message) {
        this.success = success;
        this.newBalance = newBalance;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public double getNewBalance() {
        return newBalance;
    }

    public String getMessage() {
        return message;
    }
}