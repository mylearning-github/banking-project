package com.banking.payment_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class ServiceClientConfiguration {

    @Bean
    public RestClient accountServiceRestClient(
            @Value("${account-service.base-url}") String baseUrl
    ) {
        return createRestClient(baseUrl);
    }

    @Bean
    public RestClient customerServiceRestClient(
            @Value("${customer-service.base-url}") String baseUrl
    ) {
        return createRestClient(baseUrl);
    }

    private RestClient createRestClient(String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
