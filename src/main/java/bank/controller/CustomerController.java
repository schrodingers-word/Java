package bank.controller;

import bank.dao.CustomerDAO;
import bank.domain.BusinessCustomer;
import bank.domain.Customer;
import bank.domain.IndividualCustomer;

import java.util.UUID;

public class CustomerController {
    private final CustomerDAO customerDAO;

    public CustomerController() {
        this(new CustomerDAO());
    }

    public CustomerController(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public RegistrationResult registerIndividual(String firstName, String surname, String address,
                                                 String phone, String username, String password) {
        if (isBlank(firstName) || isBlank(surname)) {
            return new RegistrationResult(false, "First name and surname are required");
        }
        String problem = checkCommonFields(address, phone, username, password);
        if (problem != null) {
            return new RegistrationResult(false, problem);
        }
        Customer customer = new IndividualCustomer(newCustomerId(), firstName.trim(), surname.trim(),
                address.trim(), phone.trim());
        return save(customer, username, password);
    }

    public RegistrationResult registerBusiness(String companyName, String registrationNumber, String address,
                                               String phone, String username, String password) {
        if (isBlank(companyName) || isBlank(registrationNumber)) {
            return new RegistrationResult(false, "Company name and registration number are required");
        }
        String problem = checkCommonFields(address, phone, username, password);
        if (problem != null) {
            return new RegistrationResult(false, problem);
        }
        Customer customer = new BusinessCustomer(newCustomerId(), companyName.trim(), registrationNumber.trim(),
                address.trim(), phone.trim());
        return save(customer, username, password);
    }

    private RegistrationResult save(Customer customer, String username, String password) {
        customer.setCredentials(username.trim(), password);
        try {
            customerDAO.save(customer);
        } catch (RuntimeException e) {
            return new RegistrationResult(false, "Registration failed: the customer could not be saved");
        }
        return new RegistrationResult(true, "Registered " + customer.getName() + ". You can now log in.");
    }

    // Returns a message describing the first problem found, or null if everything is acceptable.
    private String checkCommonFields(String address, String phone, String username, String password) {
        if (isBlank(address)) {
            return "Address is required";
        }
        if (isBlank(phone) || !phone.trim().matches("[0-9+ ]{7,15}")) {
            return "Enter a valid phone number (digits, spaces and + only, 7 to 15 characters)";
        }
        if (isBlank(username) || !username.trim().matches("[A-Za-z0-9_.]{4,30}")) {
            return "Username must be 4 to 30 letters, digits, dots or underscores";
        }
        if (password == null || password.length() < 6) {
            return "Password must be at least 6 characters";
        }
        if (customerDAO.findByUsername(username.trim()) != null) {
            return "That username is already taken";
        }
        return null;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static String newCustomerId() {
        return "CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

