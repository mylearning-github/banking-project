package com.banking.payment_service.client;

import com.banking.payment_service.dto.internal.AccountSummaryDto;
import com.banking.payment_service.dto.internal.AccountTransferRequest;
import com.banking.payment_service.dto.internal.AccountTransferResponse;
import com.banking.payment_service.exception.AccountServiceUnavailableException;
import com.banking.payment_service.exception.PaymentAccountNotFoundException;
import com.banking.payment_service.exception.PaymentRejectedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AccountServiceClient {

    private final RestClient restClient;

    public AccountServiceClient(@Qualifier("accountServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public AccountSummaryDto getAccount(String accountNumber) {
        try {
            AccountSummaryDto account = restClient.get()
                    .uri("/api/accounts/number/{accountNumber}", accountNumber)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new PaymentAccountNotFoundException(accountNumber);
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new AccountServiceUnavailableException(
                                "Account service returned HTTP "
                                        + response.getStatusCode().value() + "."
                        );
                    })
                    .body(AccountSummaryDto.class);
            if (account == null || account.accountNumber() == null
                    || account.customerId() == null || account.currency() == null
                    || account.accountStatus() == null) {
                throw new AccountServiceUnavailableException(
                        "Account service returned an invalid account response."
                );
            }
            return account;
        } catch (PaymentAccountNotFoundException | AccountServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new AccountServiceUnavailableException(
                    "Could not communicate with account service.",
                    exception
            );
        }
    }

    public AccountTransferResponse transfer(AccountTransferRequest request) {
        try {
            AccountTransferResponse response = restClient.post()
                    .uri("/api/accounts/transfers")
                    .body(request)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (httpRequest, httpResponse) -> {
                        throw new PaymentAccountNotFoundException(
                                request.sourceAccountNumber() + " or "
                                        + request.destinationAccountNumber()
                        );
                    })
                    .onStatus(status -> status.value() == 422, (httpRequest, httpResponse) -> {
                        throw new PaymentRejectedException(
                                "Account service rejected the transfer."
                        );
                    })
                    .onStatus(status -> status.value() == 409, (httpRequest, httpResponse) -> {
                        throw new PaymentRejectedException(
                                "Transfer idempotency key conflicts with an existing operation."
                        );
                    })
                    .onStatus(HttpStatusCode::isError, (httpRequest, httpResponse) -> {
                        throw new AccountServiceUnavailableException(
                                "Account service returned HTTP "
                                        + httpResponse.getStatusCode().value() + "."
                        );
                    })
                    .body(AccountTransferResponse.class);
            if (response == null
                    || !request.idempotencyKey().equals(response.operationReference())) {
                throw new AccountServiceUnavailableException(
                        "Account service returned an invalid transfer response."
                );
            }
            return response;
        } catch (PaymentAccountNotFoundException | PaymentRejectedException
                 | AccountServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new AccountServiceUnavailableException(
                    "Could not communicate with account service.",
                    exception
            );
        }
    }
}
