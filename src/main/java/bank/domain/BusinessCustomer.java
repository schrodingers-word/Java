package bank.domain;

public class BusinessCustomer extends Customer {
    private final String companyName;
    private final String registrationNumber;

    public BusinessCustomer(String customerId, String companyName, String registrationNumber, String address, String phone) {
        super(customerId, address, phone);
        this.companyName = companyName;
        this.registrationNumber = registrationNumber;
    }

    public BusinessCustomer(String customerId, String companyName, String registrationNumber, String address,
                            String phone, String username, String passwordHash) {
        super(customerId, address, phone, username, passwordHash);
        this.companyName = companyName;
        this.registrationNumber = registrationNumber;
    }

    @Override
    public String getName() {
        return companyName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }
}