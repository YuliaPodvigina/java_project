package com.finance.users;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class AnalyticsProxyController {

    private final RestClient analyticsRestClient;

    public AnalyticsProxyController(@Qualifier("analyticsRestClient") RestClient analyticsRestClient) {
        this.analyticsRestClient = analyticsRestClient;
    }

    @GetMapping("/api/stats")
    public ResponseEntity<String> stats(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to
    ) {
        return analyticsRestClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/api/stats");
                    if (from != null) {
                        uriBuilder.queryParam("from", from);
                    }
                    if (to != null) {
                        uriBuilder.queryParam("to", to);
                    }
                    return uriBuilder.build();
                })
                .header("X-User-Id", String.valueOf(user.getId()))
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/api/stats/balance")
    public ResponseEntity<String> balance(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to
    ) {
        return analyticsRestClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/api/stats/balance");
                    if (from != null) {
                        uriBuilder.queryParam("from", from);
                    }
                    if (to != null) {
                        uriBuilder.queryParam("to", to);
                    }
                    return uriBuilder.build();
                })
                .header("X-User-Id", String.valueOf(user.getId()))
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/api/budgets")
    public ResponseEntity<String> getBudget(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return analyticsRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/budgets")
                        .queryParam("year", year)
                        .queryParam("month", month)
                        .build())
                .header("X-User-Id", String.valueOf(user.getId()))
                .retrieve()
                .toEntity(String.class);
    }

    @PutMapping("/api/budgets")
    public ResponseEntity<String> saveBudget(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestBody String body
    ) {
        return analyticsRestClient.put()
                .uri("/api/budgets")
                .header("X-User-Id", String.valueOf(user.getId()))
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/api/budgets/remaining")
    public ResponseEntity<String> remainingBudget(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return analyticsRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/budgets/remaining")
                        .queryParam("year", year)
                        .queryParam("month", month)
                        .build())
                .header("X-User-Id", String.valueOf(user.getId()))
                .retrieve()
                .toEntity(String.class);
    }
}
