package com.banking.beneficiary_service.service.impl;

import com.banking.beneficiary_service.client.CustomerServiceClient;
import com.banking.beneficiary_service.dto.BeneficiaryRequestDto;
import com.banking.beneficiary_service.dto.BeneficiaryResponseDto;
import com.banking.beneficiary_service.entity.Beneficiary;
import com.banking.beneficiary_service.enums.BeneficiaryStatus;
import com.banking.beneficiary_service.exception.BeneficiaryNotFoundException;
import com.banking.beneficiary_service.exception.DuplicateBeneficiaryException;
import com.banking.beneficiary_service.repository.BeneficiaryRepository;
import com.banking.beneficiary_service.service.BeneficiaryService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Service
@Validated
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final CustomerServiceClient customerServiceClient;

    public BeneficiaryServiceImpl(
            BeneficiaryRepository beneficiaryRepository,
            CustomerServiceClient customerServiceClient
    ) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.customerServiceClient = customerServiceClient;
    }

    @Override
    @Transactional
    public BeneficiaryResponseDto create(Long customerId, BeneficiaryRequestDto request) {
        requireCustomerId(customerId);
        if (!customerId.equals(request.customerId())) {
            throw new IllegalArgumentException(
                    "Request customerId must match the customer in the URL."
            );
        }
        customerServiceClient.verifyCustomerExists(customerId);
        ensureAccountNotRegistered(customerId, request.accountNumber());

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setBeneficiaryReference("BEN-" + UUID.randomUUID());
        beneficiary.setCustomerId(customerId);
        applyRequest(beneficiary, request);
        return save(beneficiary);
    }

    @Override
    @Transactional(readOnly = true)
    public BeneficiaryResponseDto getById(Long customerId, Long beneficiaryId) {
        return toResponse(findOwnedBeneficiary(customerId, beneficiaryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeneficiaryResponseDto> getByCustomerId(Long customerId) {
        requireCustomerId(customerId);
        return beneficiaryRepository.findAllByCustomerId(customerId).stream()
                .map(BeneficiaryServiceImpl::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BeneficiaryResponseDto update(
            Long customerId,
            Long beneficiaryId,
            BeneficiaryRequestDto request
    ) {
        requireCustomerId(customerId);
        if (!customerId.equals(request.customerId())) {
            throw new IllegalArgumentException(
                    "Request customerId must match the customer in the URL."
            );
        }

        Beneficiary beneficiary = findOwnedBeneficiary(customerId, beneficiaryId);
        customerServiceClient.verifyCustomerExists(customerId);
        if (!beneficiary.getAccountNumber().equals(request.accountNumber())) {
            ensureAccountNotRegistered(customerId, request.accountNumber());
        }
        applyRequest(beneficiary, request);
        return save(beneficiary);
    }

    @Override
    @Transactional
    public void delete(Long customerId, Long beneficiaryId) {
        Beneficiary beneficiary = findOwnedBeneficiary(customerId, beneficiaryId);
        beneficiary.setStatus(BeneficiaryStatus.INACTIVE);
        save(beneficiary);
    }

    @Override
    @Transactional(readOnly = true)
    public BeneficiaryResponseDto getActiveForTransfer(Long customerId, Long beneficiaryId) {
        requireCustomerId(customerId);
        Beneficiary beneficiary = beneficiaryRepository
                .findByCustomerIdAndIdAndStatus(
                        customerId,
                        beneficiaryId,
                        BeneficiaryStatus.ACTIVE
                )
                .orElseThrow(() -> new BeneficiaryNotFoundException(beneficiaryId, customerId));
        return toResponse(beneficiary);
    }

    private Beneficiary findOwnedBeneficiary(Long customerId, Long beneficiaryId) {
        requireCustomerId(customerId);
        if (beneficiaryId == null || beneficiaryId <= 0) {
            throw new IllegalArgumentException("Beneficiary id must be a positive number.");
        }
        return beneficiaryRepository.findByCustomerIdAndId(customerId, beneficiaryId)
                .orElseThrow(() -> new BeneficiaryNotFoundException(beneficiaryId, customerId));
    }

    private void ensureAccountNotRegistered(Long customerId, String accountNumber) {
        if (beneficiaryRepository.existsByCustomerIdAndAccountNumber(customerId, accountNumber)) {
            throw new DuplicateBeneficiaryException(customerId);
        }
    }

    private void applyRequest(Beneficiary beneficiary, BeneficiaryRequestDto request) {
        beneficiary.setBeneficiaryName(request.beneficiaryName());
        beneficiary.setAccountNumber(request.accountNumber());
        beneficiary.setBankName(request.bankName());
        beneficiary.setIfscCode(request.ifscCode());
        beneficiary.setAccountType(request.accountType());
        beneficiary.setNickname(request.nickname());
        beneficiary.setStatus(request.status());
    }

    private BeneficiaryResponseDto save(Beneficiary beneficiary) {
        try {
            return toResponse(beneficiaryRepository.saveAndFlush(beneficiary));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateBeneficiaryException(beneficiary.getCustomerId());
        }
    }

    private static BeneficiaryResponseDto toResponse(Beneficiary beneficiary) {
        return new BeneficiaryResponseDto(
                beneficiary.getId(),
                beneficiary.getBeneficiaryReference(),
                beneficiary.getCustomerId(),
                beneficiary.getBeneficiaryName(),
                beneficiary.getAccountNumber(),
                beneficiary.getBankName(),
                beneficiary.getIfscCode(),
                beneficiary.getAccountType(),
                beneficiary.getNickname(),
                beneficiary.getStatus(),
                beneficiary.getCreatedAt(),
                beneficiary.getUpdatedAt()
        );
    }

    private void requireCustomerId(Long customerId) {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Customer id must be a positive number.");
        }
    }
}
