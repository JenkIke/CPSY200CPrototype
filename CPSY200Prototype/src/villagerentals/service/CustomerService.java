package villagerentals.service;

import villagerentals.model.Customer;
import villagerentals.repository.FileRepository;

import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Handles customer/client management operations.
 */
public class CustomerService {
    private final FileRepository repository;
    private final List<Customer> customers;

    public CustomerService(FileRepository repository, List<Customer> customers) {
        this.repository = repository;
        this.customers = customers;
    }

    public List<Customer> getAllCustomers() {
        Collections.sort(customers, new Comparator<Customer>() {
            @Override
            public int compare(Customer a, Customer b) {
                return Integer.compare(a.getCustomerId(), b.getCustomerId());
            }
        });
        return customers;
    }

    public Customer findCustomerById(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }
        return null;
    }

    public void addCustomer(int customerId, String lastName, String firstName, String phone, String email) throws IOException {
        if (findCustomerById(customerId) != null) {
            throw new IllegalArgumentException("A customer with that ID already exists.");
        }
        customers.add(new Customer(customerId, lastName, firstName, phone, email, false, 0.0));
        repository.saveCustomers(customers);
    }

    public void updateCustomer(int customerId, String lastName, String firstName, String phone, String email,
                               boolean banned, double discountRate) throws IOException {
        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }
        if (discountRate < 0 || discountRate > 1) {
            throw new IllegalArgumentException("Discount rate must be between 0.00 and 1.00.");
        }

        customer.setLastName(lastName);
        customer.setFirstName(firstName);
        customer.setContactPhone(phone);
        customer.setEmail(email);
        customer.setBanned(banned);
        customer.setDiscountRate(discountRate);

        repository.saveCustomers(customers);
    }
}
