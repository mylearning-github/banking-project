package com.banking.transaction_service.service;

import com.banking.transaction_service.dto.TransactionRequestDto;
import com.banking.transaction_service.dto.TransactionResponseDto;

import java.util.List;

public interface TransactionService {

    TransactionResponseDto create(TransactionRequestDto request);

    List<TransactionResponseDto> getAll();
}
