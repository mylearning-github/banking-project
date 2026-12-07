package com.banking.customer.service.impl;

import com.banking.customer.entity.Customer;
import com.banking.customer.exception.CustomerConflictException;
import com.banking.customer.exception.CustomerNotFoundException;
import com.banking.customer.repository.CustomerRepository;
import com.banking.customer.service.CustomerService;
import com.banking.customer.utility.CustomerNumberGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerNumberGenerator customerNumberGenerator;

    public CustomerServiceImpl(
            CustomerRepository customerRepository,
            CustomerNumberGenerator customerNumberGenerator
    ) {
        this.customerRepository = customerRepository;
        this.customerNumberGenerator = customerNumberGenerator;
    }

    @Override
    public Customer create(Customer customer) {
        requireCustomer(customer);
        customer.setCustomerNumber(customerNumberGenerator.generateUniqueCustomerNumber());
        ensureUnique(customer, null);
        return save(customer);
    }

    @Override
    public Customer getById(Long id) {
        requireId(id);
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Override
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    @Override
    public Customer update(Long id, Customer customer) {
        requireId(id);
        requireCustomer(customer);

        Customer existing = getById(id);

        existing.setFirstName(customer.getFirstName());
        existing.setLastName(customer.getLastName());
        existing.setEmail(customer.getEmail());
        existing.setMobileNumber(customer.getMobileNumber());
        existing.setAddress(customer.getAddress());
        existing.setStatus(customer.getStatus());

        ensureUnique(existing, id);
        return save(existing);
    }

    @Override
    public void delete(Long id) {
        customerRepository.delete(getById(id));
    }

    private Customer save(Customer customer) {
        try {
            return customerRepository.save(customer);
        } catch (DataIntegrityViolationException exception) {
            throw new CustomerConflictException(
                    "Customer conflicts with an existing record or database constraint.",
                    exception
            );
        }
    }

    private void ensureUnique(Customer customer, Long currentId) {
        boolean duplicateCustomerNumber = currentId == null
                ? customerRepository.existsByCustomerNumber(customer.getCustomerNumber())
                : customerRepository.existsByCustomerNumberAndIdNot(
                        customer.getCustomerNumber(), currentId);

        if (duplicateCustomerNumber) {
            throw new CustomerConflictException("Customer number already exists.");
        }

        boolean duplicateEmail = currentId == null
                ? customerRepository.existsByEmail(customer.getEmail())
                : customerRepository.existsByEmailAndIdNot(customer.getEmail(), currentId);

        if (duplicateEmail) {
            throw new CustomerConflictException("Email already exists.");
        }

        boolean duplicateMobileNumber = currentId == null
                ? customerRepository.existsByMobileNumber(customer.getMobileNumber())
                : customerRepository.existsByMobileNumberAndIdNot(
                        customer.getMobileNumber(), currentId);

        if (duplicateMobileNumber) {
            throw new CustomerConflictException("Mobile number already exists.");
        }
    }

    private void requireCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null.");
        }
    }

    private void requireId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Customer id must be a positive number.");
        }
    }
}
