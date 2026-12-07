package com.banking.customer.entity;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerValidationTests {

    private static Validator validator;
    private static AutoCloseable validatorFactory;

    @BeforeAll
    static void setUpValidator() {
        var factory = Validation.buildDefaultValidatorFactory();
        validatorFactory = factory::close;
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() throws Exception {
        validatorFactory.close();
    }

    @Test
    void rejectsNullRequiredFieldsAndMalformedValues() {
        var customer = new Customer(
                null,
                " ",
                null,
                "not-an-email",
                "123",
                LocalDate.now(),
                null,
                null,
                null
        );

        var violations = validator.validate(customer);

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("customerNumber")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("mobileNumber")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("dateOfBirth")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("address")));
    }

    @Test
    void validatesRequiredFieldsInsideReusableAddress() {
        var address = new Address("", null, null, null, null);
        var customer = new Customer(
                "CUST-001",
                "Taylor",
                "Customer",
                "taylor@example.com",
                "+14155552671",
                LocalDate.of(1990, 1, 1),
                "UNSPECIFIED",
                address,
                "ACTIVE"
        );

        var violations = validator.validate(customer);

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("address.addressLine")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("address.city")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("address.postalCode")));
    }
}
