package com.banking.payment_service.service.impl;

import com.banking.payment_service.client.AccountServiceClient;
import com.banking.payment_service.client.CustomerServiceClient;
import com.banking.payment_service.dto.PaymentRequestDto;
import com.banking.payment_service.dto.internal.AccountSummaryDto;
import com.banking.payment_service.dto.internal.AccountTransferResponse;
import com.banking.payment_service.entity.Payment;
import com.banking.payment_service.enums.PaymentMode;
import com.banking.payment_service.enums.PaymentStatus;
import com.banking.payment_service.exception.PaymentRejectedException;
import com.banking.payment_service.exception.UnauthorizedPaymentException;
import com.banking.payment_service.repository.PaymentRepository;
import com.banking.payment_service.utility.IdempotencyKeyGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CustomerServiceClient customerServiceClient;

    @Mock
    private AccountServiceClient accountServiceClient;

    @Mock
    private IdempotencyKeyGenerator idempotencyKeyGenerator;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl(
                paymentRepository,
                customerServiceClient,
                accountServiceClient,
                idempotencyKeyGenerator
        );
    }

    @Test
    void duplicateIdempotencyKeyReturnsExistingPayment() {
        Payment payment = new Payment();
        payment.setId(8L);
        payment.setIdempotencyKey("A1b2C3");
        payment.setCustomerId(4L);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        when(paymentRepository.findByIdempotencyKey("A1b2C3"))
                .thenReturn(Optional.of(payment));

        var result = paymentService.create(request());

        assertEquals(8L, result.id());
        assertEquals(PaymentStatus.SUCCESS, result.paymentStatus());
        verify(customerServiceClient, never()).verifyCustomerExists(any());
        verify(accountServiceClient, never()).transfer(any());
    }

    @Test
    void rejectsCustomerWhoDoesNotOwnSourceAccount() {
        when(paymentRepository.findByIdempotencyKey("A1b2C3")).thenReturn(Optional.empty());
        when(accountServiceClient.getAccount("1234567890"))
                .thenReturn(account("1234567890", 9L, "ACTIVE", "100.00"));

        assertThrows(UnauthorizedPaymentException.class, () -> paymentService.create(request()));
        verify(paymentRepository, never()).saveAndFlush(any());
        verify(accountServiceClient, never()).transfer(any());
    }

    @Test
    void rejectsInsufficientBalanceBeforeCreatingPayment() {
        when(paymentRepository.findByIdempotencyKey("A1b2C3")).thenReturn(Optional.empty());
        when(accountServiceClient.getAccount("1234567890"))
                .thenReturn(account("1234567890", 4L, "ACTIVE", "5.00"));
        when(accountServiceClient.getAccount("9876543210"))
                .thenReturn(account("9876543210", 7L, "ACTIVE", "20.00"));

        assertThrows(PaymentRejectedException.class, () -> paymentService.create(request()));
        verify(paymentRepository, never()).saveAndFlush(any());
        verify(accountServiceClient, never()).transfer(any());
    }

    @Test
    void validPaymentTransfersAndIsPersistedAsSuccessful() {
        when(paymentRepository.findByIdempotencyKey("A1b2C3")).thenReturn(Optional.empty());
        when(accountServiceClient.getAccount("1234567890"))
                .thenReturn(account("1234567890", 4L, "ACTIVE", "100.00"));
        when(accountServiceClient.getAccount("9876543210"))
                .thenReturn(account("9876543210", 7L, "ACTIVE", "20.00"));
        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(accountServiceClient.transfer(any()))
                .thenReturn(new AccountTransferResponse(
                        "A1b2C3",
                        "1234567890",
                        "9876543210",
                        new BigDecimal("90.00"),
                        new BigDecimal("30.00")
                ));

        var result = paymentService.create(request());

        assertEquals(PaymentStatus.SUCCESS, result.paymentStatus());
        assertTrue(result.paymentReference().startsWith("PAY-"));
        verify(accountServiceClient).transfer(any());
    }

    @Test
    void generatesSixCharacterAlphanumericKeyWhenOmitted() {
        when(idempotencyKeyGenerator.generate()).thenReturn("A1b2C3");
        when(paymentRepository.existsByIdempotencyKey("A1b2C3")).thenReturn(false);
        when(accountServiceClient.getAccount("1234567890"))
                .thenReturn(account("1234567890", 4L, "ACTIVE", "100.00"));
        when(accountServiceClient.getAccount("9876543210"))
                .thenReturn(account("9876543210", 7L, "ACTIVE", "20.00"));
        when(paymentRepository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(accountServiceClient.transfer(any()))
                .thenReturn(new AccountTransferResponse(
                        "A1b2C3",
                        "1234567890",
                        "9876543210",
                        new BigDecimal("90.00"),
                        new BigDecimal("30.00")
                ));

        var result = paymentService.create(request(null));

        assertEquals("A1b2C3", result.idempotencyKey());
        assertTrue(result.idempotencyKey().matches("(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{6}"));
    }

    private static PaymentRequestDto request() {
        return request("A1b2C3");
    }

    private static PaymentRequestDto request(String idempotencyKey) {
        return new PaymentRequestDto(
                idempotencyKey,
                4L,
                "1234567890",
                "9876543210",
                null,
                new BigDecimal("10.00"),
                "INR",
                PaymentMode.INTERNAL_TRANSFER,
                "Test transfer"
        );
    }

    private static AccountSummaryDto account(
            String accountNumber,
            Long customerId,
            String status,
            String balance
    ) {
        return new AccountSummaryDto(
                customerId,
                accountNumber,
                customerId,
                new BigDecimal(balance),
                "INR",
                status
        );
    }
}
