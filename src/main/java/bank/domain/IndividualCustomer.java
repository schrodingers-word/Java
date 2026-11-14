package bank.domain;

public class IndividualCustomer extends Customer {
    private final String firstName;
    private final String surname;

    public IndividualCustomer(String customerId, String firstName, String surname, String address, String phone) {
        super(customerId, address, phone);
        this.firstName = firstName;
        this.surname = surname;
    }

    public IndividualCustomer(String customerId, String firstName, String surname, String address,
                              String phone, String username, String passwordHash) {
        super(customerId, address, phone, username, passwordHash);
        this.firstName = firstName;
        this.surname = surname;
    }

    @Override
    public String getName() {
        return firstName + " " + surname;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }
}