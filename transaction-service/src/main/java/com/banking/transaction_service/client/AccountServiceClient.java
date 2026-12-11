package com.banking.transaction_service.client;

import com.banking.transaction_service.dto.AccountBalanceTransactionRequest;
import com.banking.transaction_service.dto.AccountSummaryDto;
import com.banking.transaction_service.exception.AccountNotFoundException;
import com.banking.transaction_service.exception.AccountOperationRejectedException;
import com.banking.transaction_service.exception.AccountServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class AccountServiceClient {

    private final RestClient restClient;

    public AccountServiceClient(@Qualifier("accountServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public AccountSummaryDto applyBalanceTransaction(
            Long accountId,
            AccountBalanceTransactionRequest request
    ) {
        try {
            AccountSummaryDto account = restClient.post()
                    .uri("/api/accounts/{accountId}/balance-transactions", accountId)
                    .body(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (httpRequest, response) -> {
                        throw new AccountOperationRejectedException(
                                errorDetail(response)
                        );
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (httpRequest, response) -> {
                        throw new AccountServiceUnavailableException(
                                "Account service returned HTTP "
                                        + response.getStatusCode().value() + "."
                        );
                    })
                    .body(AccountSummaryDto.class);

            if (account == null || !accountId.equals(account.id())
                    || account.accountNumber() == null || account.currency() == null) {
                throw new AccountServiceUnavailableException(
                        "Account service returned an invalid account response."
                );
            }
            return account;
        } catch (AccountOperationRejectedException | AccountServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new AccountServiceUnavailableException(
                    "Could not communicate with account service.",
                    exception
            );
        }
    }

    public AccountSummaryDto getAccount(Long accountId) {
        try {
            AccountSummaryDto account = restClient.get()
                    .uri("/api/accounts/{accountId}", accountId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (httpRequest, response) -> {
                        throw new AccountNotFoundException(accountId);
                    })
                    .onStatus(HttpStatusCode::isError, (httpRequest, response) -> {
                        throw new AccountServiceUnavailableException(
                                "Account service returned HTTP "
                                        + response.getStatusCode().value() + "."
                        );
                    })
                    .body(AccountSummaryDto.class);
            if (account == null || !accountId.equals(account.id())
                    || account.accountNumber() == null || account.currency() == null) {
                throw new AccountServiceUnavailableException(
                        "Account service returned an invalid account response."
                );
            }
            return account;
        } catch (AccountNotFoundException | AccountServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new AccountServiceUnavailableException(
                    "Could not communicate with account service.",
                    exception
            );
        }
    }

    private static String errorDetail(ClientHttpResponse response) throws IOException {
        String detail = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8).trim();
        return detail.isBlank()
                ? "Account service rejected the transaction (HTTP "
                        + response.getStatusCode().value() + ")."
                : detail;
    }
}
