package com.banking.account.mapper;

import com.banking.account.dto.AccountRequestDto;
import com.banking.account.dto.AccountResponseDto;
import com.banking.account.entity.Account;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    private final ModelMapper modelMapper;

    public AccountMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.modelMapper.typeMap(AccountRequestDto.class, Account.class)
                .addMappings(mapping -> {
                    mapping.skip(Account::setId);
                    mapping.skip(Account::setAccountNumber);
                    mapping.skip(Account::setCreatedAt);
                    mapping.skip(Account::setUpdatedAt);
                });
    }

    public Account toEntity(AccountRequestDto request) {
        return modelMapper.map(request, Account.class);
    }

    public AccountResponseDto toResponse(Account account) {
        return modelMapper.map(account, AccountResponseDto.class);
    }
}
