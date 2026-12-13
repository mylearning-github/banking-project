package com.banking.payment_service.client;

import com.banking.payment_service.dto.internal.CustomerSummaryDto;
import com.banking.payment_service.exception.CustomerServiceUnavailableException;
import com.banking.payment_service.exception.PaymentCustomerNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CustomerServiceClient {

    private final RestClient restClient;

    public CustomerServiceClient(@Qualifier("customerServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public void verifyCustomerExists(Long customerId) {
        try {
            CustomerSummaryDto customer = restClient.get()
                    .uri("/{customerId}", customerId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new PaymentCustomerNotFoundException(customerId);
                    })
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw new CustomerServiceUnavailableException(
                                "Customer service returned HTTP "
                                        + response.getStatusCode().value() + "."
                        );
                    })
                    .body(CustomerSummaryDto.class);
            if (customer == null || !customerId.equals(customer.id())) {
                throw new CustomerServiceUnavailableException(
                        "Customer service returned an invalid customer response."
                );
            }
        } catch (PaymentCustomerNotFoundException | CustomerServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new CustomerServiceUnavailableException(
                    "Could not communicate with customer service.",
                    exception
            );
        }
    }
}
