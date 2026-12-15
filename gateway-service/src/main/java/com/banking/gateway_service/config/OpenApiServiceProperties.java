package com.banking.gateway_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "banking.openapi")
public record OpenApiServiceProperties(Map<String, ServiceEndpoint> services) {

    public record ServiceEndpoint(String baseUrl, String contextPath) {
    }
}
