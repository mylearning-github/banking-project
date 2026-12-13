package com.banking.payment_service.service;

import com.banking.payment_service.dto.PaymentRequestDto;
import com.banking.payment_service.dto.PaymentResponseDto;

import java.util.List;

public interface PaymentService {

    PaymentResponseDto create(PaymentRequestDto request);

    PaymentResponseDto getByReference(String reference);

    List<PaymentResponseDto> getByCustomerId(Long customerId);

    List<PaymentResponseDto> getByAccountNumber(String accountNumber);
}
