package com.banking.customer.dto;

public record CustomerResponseDto(
        Long id,
        String customerNumber,
        String firstName,
        String lastName,
        String email,
        String mobileNumber,
        String address,
        String status
) {
}
