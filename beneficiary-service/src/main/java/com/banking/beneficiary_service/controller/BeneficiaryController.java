package com.banking.beneficiary_service.controller;

import com.banking.beneficiary_service.dto.BeneficiaryRequestDto;
import com.banking.beneficiary_service.dto.BeneficiaryResponseDto;
import com.banking.beneficiary_service.service.BeneficiaryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/customers/{customerId}/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping
    public ResponseEntity<BeneficiaryResponseDto> create(
            @PathVariable @Positive Long customerId,
            @Valid @RequestBody BeneficiaryRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(beneficiaryService.create(customerId, request));
    }

    @GetMapping
    public List<BeneficiaryResponseDto> getByCustomerId(
            @PathVariable @Positive Long customerId
    ) {
        return beneficiaryService.getByCustomerId(customerId);
    }

    @GetMapping("/{beneficiaryId}")
    public BeneficiaryResponseDto getById(
            @PathVariable @Positive Long customerId,
            @PathVariable @Positive Long beneficiaryId
    ) {
        return beneficiaryService.getById(customerId, beneficiaryId);
    }

    @GetMapping("/{beneficiaryId}/active-for-transfer")
    public BeneficiaryResponseDto getActiveForTransfer(
            @PathVariable @Positive Long customerId,
            @PathVariable @Positive Long beneficiaryId
    ) {
        return beneficiaryService.getActiveForTransfer(customerId, beneficiaryId);
    }

    @PutMapping("/{beneficiaryId}")
    public BeneficiaryResponseDto update(
            @PathVariable @Positive Long customerId,
            @PathVariable @Positive Long beneficiaryId,
            @Valid @RequestBody BeneficiaryRequestDto request
    ) {
        return beneficiaryService.update(customerId, beneficiaryId, request);
    }

    @DeleteMapping("/{beneficiaryId}")
    public ResponseEntity<Void> delete(
            @PathVariable @Positive Long customerId,
            @PathVariable @Positive Long beneficiaryId
    ) {
        beneficiaryService.delete(customerId, beneficiaryId);
        return ResponseEntity.noContent().build();
    }
}
