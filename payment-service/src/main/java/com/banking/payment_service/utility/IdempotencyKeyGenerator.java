package com.banking.payment_service.utility;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class IdempotencyKeyGenerator {

    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final char[] ALPHANUMERIC = (LETTERS + DIGITS).toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    public String generate() {
        char[] key = new char[6];
        key[0] = LETTERS.charAt(RANDOM.nextInt(LETTERS.length()));
        key[1] = DIGITS.charAt(RANDOM.nextInt(DIGITS.length()));
        for (int index = 2; index < key.length; index++) {
            key[index] = ALPHANUMERIC[RANDOM.nextInt(ALPHANUMERIC.length)];
        }

        for (int index = key.length - 1; index > 0; index--) {
            int swapIndex = RANDOM.nextInt(index + 1);
            char current = key[index];
            key[index] = key[swapIndex];
            key[swapIndex] = current;
        }
        return new String(key);
    }
}
