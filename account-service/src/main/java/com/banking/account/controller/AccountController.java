package com.banking.account.controller;

import com.banking.account.dto.AccountRequestDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.dto.BalanceTransactionRequestDto;
import com.banking.account.dto.AccountTransferRequestDto;
import com.banking.account.dto.AccountTransferResponseDto;
import com.banking.account.mapper.AccountMapper;
import com.banking.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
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
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Create, retrieve, update, and delete bank accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountMapper accountMapper;

    public AccountController(AccountService accountService, AccountMapper accountMapper) {
        this.accountService = accountService;
        this.accountMapper = accountMapper;
    }

    @PostMapping
    @Operation(summary = "Create an account", description = "Creates an account and generates a unique 10-digit account number.")
    public ResponseEntity<AccountResponseDto> create(
            @Valid @RequestBody AccountRequestDto request
    ) {
        AccountResponseDto response = accountMapper.toResponse(
                accountService.create(accountMapper.toEntity(request))
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List accounts", description = "Returns all accounts.")
    public List<AccountResponseDto> getAll() {
        return accountService.getAll().stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an account by ID")
    public AccountResponseDto getById(@PathVariable @Positive Long id) {
        return accountMapper.toResponse(accountService.getById(id));
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get an account by account number")
    public AccountResponseDto getByAccountNumber(
            @PathVariable
            @Pattern(regexp = "^[0-9]{10}$", message = "Account number must be exactly 10 digits")
            String accountNumber
    ) {
        return accountMapper.toResponse(accountService.getByAccountNumber(accountNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List accounts for a customer")
    public List<AccountResponseDto> getByCustomerId(
            @PathVariable @Positive Long customerId
    ) {
        return accountService.getByCustomerId(customerId).stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an account", description = "Updates account details without changing its account number or balance. Use balance-transactions to change the balance.")
    public AccountResponseDto update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AccountRequestDto request
    ) {
        return accountMapper.toResponse(
                accountService.update(id, accountMapper.toEntity(request))
        );
    }

    @PostMapping("/{id}/balance-transactions")
    @Operation(summary = "Apply a balance transaction", description = "Applies an idempotent credit or debit to an active account.")
    public AccountResponseDto applyBalanceTransaction(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BalanceTransactionRequestDto request
    ) {
        return accountMapper.toResponse(accountService.applyBalanceTransaction(id, request));
    }

    @PostMapping("/transfers")
    @Operation(summary = "Transfer between accounts", description = "Atomically validates and transfers funds between two accounts.")
    public AccountTransferResponseDto transfer(
            @Valid @RequestBody AccountTransferRequestDto request
    ) {
        return accountService.transfer(request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an account")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
