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
        String validationError = validateCommonFields(address, phone, username, password);
        if (validationError != null) {
            return new RegistrationResult(false, validationError);
        }

        String customerId = "CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        IndividualCustomer customer = new IndividualCustomer(
                customerId,
                firstName.trim(),
                surname.trim(),
                address.trim(),
                phone.trim()
        );
        return saveCustomer(customer, username.trim(), password);
    }

    public RegistrationResult registerBusiness(String companyName, String registrationNumber, String address,
                                               String phone, String username, String password) {
        if (isBlank(companyName) || isBlank(registrationNumber)) {
            return new RegistrationResult(false, "Company name and registration number are required");
        }
        String validationError = validateCommonFields(address, phone, username, password);
        if (validationError != null) {
            return new RegistrationResult(false, validationError);
        }

        String customerId = "CUST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BusinessCustomer customer = new BusinessCustomer(
                customerId,
                companyName.trim(),
                registrationNumber.trim(),
                address.trim(),
                phone.trim()
        );
        return saveCustomer(customer, username.trim(), password);
    }

    private String validateCommonFields(String address, String phone, String username, String password) {
        if (isBlank(address)) {
            return "Address is required";
        }
        if (!isValidPhone(phone)) {
            return "Phone number must be 7 to 15 digits (spaces and + allowed)";
        }
        if (!isValidUsername(username)) {
            return "Username must be 4 to 30 characters using letters, numbers, underscores, or dots";
        }
        if (password == null || password.length() < 6) {
            return "Password must be at least 6 characters";
        }
        if (customerDAO.findByUsername(username.trim()) != null) {
            return "Username is already taken";
        }
        return null;
    }

    private RegistrationResult saveCustomer(Customer customer, String username, String password) {
        customer.setCredentials(username, password);
        customerDAO.save(customer);
        return new RegistrationResult(true, "Registered " + customer.getName() + ". You can now log in.");
    }

    private boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String trimmed = phone.trim();
        if (trimmed.length() < 7 || trimmed.length() > 15) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isDigit(c) && c != '+' && c != ' ') {
                return false;
            }
        }
        return true;
    }

    private boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }
        String trimmed = username.trim();
        if (trimmed.length() < 4 || trimmed.length() > 30) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_' && c != '.') {
                return false;
            }
        }
        return true;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}