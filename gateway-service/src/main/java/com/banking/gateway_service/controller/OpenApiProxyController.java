package com.banking.gateway_service.controller;

import com.banking.gateway_service.config.OpenApiServiceProperties;
import com.banking.gateway_service.config.OpenApiServiceProperties.ServiceEndpoint;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class OpenApiProxyController {

    private final RestClient restClient;
    private final OpenApiServiceProperties properties;

    public OpenApiProxyController(
            RestClient openApiRestClient,
            OpenApiServiceProperties properties
    ) {
        this.restClient = openApiRestClient;
        this.properties = properties;
    }

    @GetMapping("/openapi/{serviceName}")
    public JsonNode getServiceApiDefinition(@PathVariable String serviceName) {
        ServiceEndpoint endpoint = properties.services().get(serviceName);
        if (endpoint == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown API service.");
        }

        try {
            JsonNode apiDefinition = restClient.get()
                    .uri(endpoint.baseUrl() + endpoint.contextPath() + "/v3/api-docs")
                    .retrieve()
                    .body(JsonNode.class);

            if (!(apiDefinition instanceof ObjectNode apiObject)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "The downstream service returned an invalid OpenAPI document."
                );
            }

            apiObject.set(
                    "servers",
                    JsonNodeFactory.instance.arrayNode().add(
                            JsonNodeFactory.instance.objectNode().put("url", endpoint.contextPath())
                    )
            );
            return apiObject;
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not retrieve the OpenAPI document from " + serviceName + ".",
                    exception
            );
        }
    }
}
