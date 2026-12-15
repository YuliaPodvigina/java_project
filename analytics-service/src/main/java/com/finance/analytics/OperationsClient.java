package com.finance.analytics;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OperationsClient {

    private final RestClient restClient;

    public OperationsClient(@Value("${operations.service.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public List<OperationDto> findOperations(Long userId, LocalDate from, LocalDate to) {
        OperationDto[] body = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/operations")
                        .queryParam("from", from)
                        .queryParam("to", to)
                        .build())
                .header("X-User-Id", String.valueOf(userId))
                .retrieve()
                .body(OperationDto[].class);
        if (body == null) {
            return List.of();
        }
        return List.of(body);
    }
}
