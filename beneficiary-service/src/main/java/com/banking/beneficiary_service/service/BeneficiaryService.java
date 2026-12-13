package com.banking.beneficiary_service.service;

import com.banking.beneficiary_service.dto.BeneficiaryRequestDto;
import com.banking.beneficiary_service.dto.BeneficiaryResponseDto;

import java.util.List;

public interface BeneficiaryService {

    BeneficiaryResponseDto create(Long customerId, BeneficiaryRequestDto request);

    BeneficiaryResponseDto getById(Long customerId, Long beneficiaryId);

    List<BeneficiaryResponseDto> getByCustomerId(Long customerId);

    BeneficiaryResponseDto update(
            Long customerId,
            Long beneficiaryId,
            BeneficiaryRequestDto request
    );

    void delete(Long customerId, Long beneficiaryId);

    BeneficiaryResponseDto getActiveForTransfer(Long customerId, Long beneficiaryId);
}
