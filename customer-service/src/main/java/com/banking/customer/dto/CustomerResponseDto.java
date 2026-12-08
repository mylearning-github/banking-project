package com.banking.customer.dto;

import com.banking.customer.entity.CustomerStatus;

public record CustomerResponseDto(
        Long id,
        String customerNumber,
        String firstName,
        String lastName,
        String email,
        String mobileNumber,
        String address,
        CustomerStatus status
) {
}
