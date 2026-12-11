package com.banking.account.utility;

import com.banking.account.exception.AccountConflictException;
import com.banking.account.repository.AccountRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;

@Component
public class AccountNumberGenerator {

    private static final int ACCOUNT_NUMBER_LENGTH = 10;
    private static final int MAX_ATTEMPTS = 20;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;

    public AccountNumberGenerator(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String generateUniqueAccountNumber() {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String candidate = String.format(
                    Locale.ROOT,
                    "%d%09d",
                    RANDOM.nextInt(9) + 1,
                    RANDOM.nextInt(1_000_000_000)
            );

            if (candidate.length() == ACCOUNT_NUMBER_LENGTH
                    && !accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }

        throw new AccountConflictException(
                "Could not generate an available account number; please retry."
        );
    }
}
