package com.banking.customer.utility;

import com.banking.customer.exception.CustomerConflictException;
import com.banking.customer.repository.CustomerRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;

@Component
public class CustomerNumberGenerator {

    private static final int MAX_ATTEMPTS = 20;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CustomerRepository customerRepository;

    public CustomerNumberGenerator(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public String generateUniqueCustomerNumber() {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String candidate = String.format(
                    Locale.ROOT,
                    "%d%09d",
                    RANDOM.nextInt(9) + 1,
                    RANDOM.nextInt(1_000_000_000)
            );

            if (!customerRepository.existsByCustomerNumber(candidate)) {
                return candidate;
            }
        }

        throw new CustomerConflictException(
                "Could not generate an available customer number; please retry."
        );
    }
}
