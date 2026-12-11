package com.banking.account.client;

import com.banking.account.dto.CustomerSummaryDto;
import com.banking.account.exception.CustomerServiceUnavailableException;
import com.banking.account.exception.RelatedCustomerNotFoundException;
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
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Customer id must be a positive number.");
        }

        try {
            CustomerSummaryDto customer = restClient.get()
                    .uri("/api/customers/{customerId}", customerId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                                throw new RelatedCustomerNotFoundException(customerId);
                            }
                    )
                    .onStatus(
                            HttpStatusCode::isError,
                            (request, response) -> {
                                throw new CustomerServiceUnavailableException(
                                        "Customer service returned HTTP "
                                                + response.getStatusCode().value() + "."
                                );
                            }
                    )
                    .body(CustomerSummaryDto.class);

            if (customer == null || customer.id() == null
                    || !customerId.equals(customer.id())) {
                throw new CustomerServiceUnavailableException(
                        "Customer service returned an invalid customer response."
                );
            }
        } catch (RelatedCustomerNotFoundException | CustomerServiceUnavailableException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new CustomerServiceUnavailableException(
                    "Could not communicate with customer service.",
                    exception
            );
        }
    }
}
