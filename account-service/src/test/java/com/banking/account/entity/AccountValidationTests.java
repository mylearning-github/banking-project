package com.banking.account.entity;

import com.banking.account.enums.AccountStatus;
import com.banking.account.enums.AccountType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountValidationTests {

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
    void rejectsMalformedAccountFields() {
        Account account = new Account();
        account.setAccountNumber("123");
        account.setCustomerId(0L);
        account.setAccountType(AccountType.SAVINGS);
        account.setIfscCode("invalid");
        account.setBalance(new BigDecimal("-1.00"));
        account.setCurrency("usd");
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());

        var violations = validator.validate(account);

        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("accountNumber")));
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("customerId")));
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("ifscCode")));
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("balance")));
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("currency")));
    }
}
