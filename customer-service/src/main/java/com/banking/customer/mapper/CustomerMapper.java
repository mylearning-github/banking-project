package com.banking.customer.mapper;

import com.banking.customer.dto.CustomerRequestDto;
import com.banking.customer.dto.CustomerResponseDto;
import com.banking.customer.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequestDto request) {
        Customer customer = new Customer();
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setMobileNumber(request.mobileNumber());
        customer.setAddress(request.address());
        customer.setStatus(request.status());
        return customer;
    }

    public CustomerResponseDto toResponse(Customer customer) {
        return new CustomerResponseDto(
                customer.getId(),
                customer.getCustomerNumber(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getMobileNumber(),
                customer.getAddress(),
                customer.getStatus()
        );
    }
}
