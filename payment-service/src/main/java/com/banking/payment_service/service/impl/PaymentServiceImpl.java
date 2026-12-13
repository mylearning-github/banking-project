package com.banking.payment_service.service.impl;

import com.banking.payment_service.client.AccountServiceClient;
import com.banking.payment_service.client.CustomerServiceClient;
import com.banking.payment_service.dto.PaymentRequestDto;
import com.banking.payment_service.dto.PaymentResponseDto;
import com.banking.payment_service.dto.internal.AccountSummaryDto;
import com.banking.payment_service.dto.internal.AccountTransferRequest;
import com.banking.payment_service.entity.Payment;
import com.banking.payment_service.enums.PaymentStatus;
import com.banking.payment_service.exception.PaymentRejectedException;
import com.banking.payment_service.exception.PaymentNotFoundException;
import com.banking.payment_service.exception.UnauthorizedPaymentException;
import com.banking.payment_service.repository.PaymentRepository;
import com.banking.payment_service.service.PaymentService;
import com.banking.payment_service.utility.IdempotencyKeyGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CustomerServiceClient customerServiceClient;
    private final AccountServiceClient accountServiceClient;
    private final IdempotencyKeyGenerator idempotencyKeyGenerator;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            CustomerServiceClient customerServiceClient,
            AccountServiceClient accountServiceClient,
            IdempotencyKeyGenerator idempotencyKeyGenerator
    ) {
        this.paymentRepository = paymentRepository;
        this.customerServiceClient = customerServiceClient;
        this.accountServiceClient = accountServiceClient;
        this.idempotencyKeyGenerator = idempotencyKeyGenerator;
    }

    @Override
    public PaymentResponseDto create(PaymentRequestDto request) {
        String idempotencyKey = request.idempotencyKey();
        boolean generatedKey = idempotencyKey == null;
        if (generatedKey) {
            idempotencyKey = generateUniqueIdempotencyKey();
        } else {
            Payment existing = paymentRepository.findByIdempotencyKey(idempotencyKey)
                    .orElse(null);
            if (existing != null) {
                if (!existing.getCustomerId().equals(request.customerId())) {
                    throw new UnauthorizedPaymentException();
                }
                return toResponse(existing);
            }
        }

        if (request.sourceAccountNumber().equals(request.destinationAccountNumber())) {
            throw new PaymentRejectedException(
                    "Source and destination accounts must be different."
            );
        }

        customerServiceClient.verifyCustomerExists(request.customerId());
        AccountSummaryDto source = accountServiceClient.getAccount(request.sourceAccountNumber());
        AccountSummaryDto destination =
                accountServiceClient.getAccount(request.destinationAccountNumber());

        if (!request.customerId().equals(source.customerId())) {
            throw new UnauthorizedPaymentException();
        }
        if ("BLOCKED".equals(source.accountStatus())) {
            throw new PaymentRejectedException("Source account is blocked.");
        }
        if (!"ACTIVE".equals(source.accountStatus())) {
            throw new PaymentRejectedException("Source account is not active.");
        }
        if ("CLOSED".equals(destination.accountStatus())) {
            throw new PaymentRejectedException("Destination account is closed.");
        }
        if (!request.currency().equals(source.currency())
                || !request.currency().equals(destination.currency())) {
            throw new PaymentRejectedException(
                    "Payment currency must match both account currencies."
            );
        }
        if (source.balance() == null || source.balance().compareTo(request.amount()) < 0) {
            throw new PaymentRejectedException("Insufficient balance.");
        }

        Payment payment = null;
        for (int attempt = 0; attempt < 5; attempt++) {
            payment = newPayment(request, idempotencyKey);
            try {
                payment = paymentRepository.saveAndFlush(payment);
                break;
            } catch (DataIntegrityViolationException exception) {
                Payment duplicate = paymentRepository.findByIdempotencyKey(idempotencyKey)
                        .orElse(null);
                if (duplicate != null && !generatedKey) {
                    if (!duplicate.getCustomerId().equals(request.customerId())) {
                        throw new UnauthorizedPaymentException();
                    }
                    return toResponse(duplicate);
                }
                if (!generatedKey || attempt == 4) {
                    throw exception;
                }
                idempotencyKey = generateUniqueIdempotencyKey();
            }
        }

        try {
            accountServiceClient.transfer(new AccountTransferRequest(
                    payment.getIdempotencyKey(),
                    payment.getCustomerId(),
                    payment.getSourceAccountNumber(),
                    payment.getDestinationAccountNumber(),
                    payment.getAmount(),
                    payment.getCurrency()
            ));
        } catch (PaymentRejectedException exception) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason(limitFailureReason(exception.getMessage()));
            payment.setCompletedAt(LocalDateTime.now());
            paymentRepository.saveAndFlush(payment);
            throw exception;
        }

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setCompletedAt(LocalDateTime.now());
        return toResponse(paymentRepository.saveAndFlush(payment));
    }

    @Override
    public PaymentResponseDto getByReference(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("Payment reference must not be blank.");
        }
        return paymentRepository.findByPaymentReference(reference)
                .map(PaymentServiceImpl::toResponse)
                .orElseThrow(() -> new PaymentNotFoundException(reference));
    }

    @Override
    public List<PaymentResponseDto> getByCustomerId(Long customerId) {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Customer id must be a positive number.");
        }
        return paymentRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(PaymentServiceImpl::toResponse)
                .toList();
    }

    @Override
    public List<PaymentResponseDto> getByAccountNumber(String accountNumber) {
        if (accountNumber == null || !accountNumber.matches("^[0-9]{10}$")) {
            throw new IllegalArgumentException("Account number must be exactly 10 digits.");
        }
        return paymentRepository
                .findAllBySourceAccountNumberOrDestinationAccountNumberOrderByCreatedAtDesc(
                        accountNumber,
                        accountNumber
                )
                .stream()
                .map(PaymentServiceImpl::toResponse)
                .toList();
    }

    private String generateUniqueIdempotencyKey() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String key = idempotencyKeyGenerator.generate();
            if (!paymentRepository.existsByIdempotencyKey(key)) {
                return key;
            }
        }
        throw new IllegalStateException("Could not generate a unique idempotency key.");
    }

    private Payment newPayment(PaymentRequestDto request, String idempotencyKey) {
        Payment payment = new Payment();
        payment.setPaymentReference("PAY-" + UUID.randomUUID());
        payment.setIdempotencyKey(idempotencyKey);
        payment.setCustomerId(request.customerId());
        payment.setSourceAccountNumber(request.sourceAccountNumber());
        payment.setDestinationAccountNumber(request.destinationAccountNumber());
        payment.setBeneficiaryId(request.beneficiaryId());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());
        payment.setPaymentMode(request.paymentMode());
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setRemarks(request.remarks());
        return payment;
    }

    private static String limitFailureReason(String reason) {
        return reason.length() <= 500 ? reason : reason.substring(0, 500);
    }

    private static PaymentResponseDto toResponse(Payment payment) {
        return new PaymentResponseDto(
                payment.getId(),
                payment.getPaymentReference(),
                payment.getIdempotencyKey(),
                payment.getCustomerId(),
                payment.getSourceAccountNumber(),
                payment.getDestinationAccountNumber(),
                payment.getBeneficiaryId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMode(),
                payment.getPaymentStatus(),
                payment.getRemarks(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt(),
                payment.getCompletedAt()
        );
    }
}
