package com.banking.customer.service;

import com.banking.customer.entity.Customer;
import jakarta.validation.Valid;

import java.util.List;

public interface CustomerService {

    Customer create(@Valid Customer customer);

    Customer getById(Long id);

    List<Customer> getAll();

    Customer update(Long id, @Valid Customer customer);

    void delete(Long id);
}
