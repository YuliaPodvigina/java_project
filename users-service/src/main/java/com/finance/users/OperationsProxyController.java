package com.finance.users;

import java.net.URI;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

@RestController
public class OperationsProxyController {

    private final RestClient operationsRestClient;

    public OperationsProxyController(@Qualifier("operationsRestClient") RestClient operationsRestClient) {
        this.operationsRestClient = operationsRestClient;
    }

    @GetMapping("/api/categories")
    public ResponseEntity<String> listCategories(@AuthenticationPrincipal AppUserDetails user) {
        return get("/api/categories", user.getId());
    }

    @PostMapping("/api/categories")
    public ResponseEntity<String> createCategory(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestBody String body
    ) {
        return post("/api/categories", user.getId(), body);
    }

    @PutMapping("/api/categories/{id}")
    public ResponseEntity<String> updateCategory(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long id,
            @RequestBody String body
    ) {
        return put("/api/categories/" + id, user.getId(), body);
    }

    @DeleteMapping("/api/categories/{id}")
    public ResponseEntity<String> deleteCategory(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long id
    ) {
        return delete("/api/categories/" + id, user.getId());
    }

    @GetMapping("/api/operations")
    public ResponseEntity<String> listOperations(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to
    ) {
        return operationsRestClient.get()
                .uri(uriBuilder -> operationsUri(uriBuilder, type, categoryId, from, to))
                .header("X-User-Id", String.valueOf(user.getId()))
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/api/operations/{id}")
    public ResponseEntity<String> getOperation(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long id
    ) {
        return get("/api/operations/" + id, user.getId());
    }

    @PostMapping("/api/operations")
    public ResponseEntity<String> createOperation(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestBody String body
    ) {
        return post("/api/operations", user.getId(), body);
    }

    @PutMapping("/api/operations/{id}")
    public ResponseEntity<String> updateOperation(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long id,
            @RequestBody String body
    ) {
        return put("/api/operations/" + id, user.getId(), body);
    }

    @DeleteMapping("/api/operations/{id}")
    public ResponseEntity<String> deleteOperation(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long id
    ) {
        return delete("/api/operations/" + id, user.getId());
    }

    private URI operationsUri(UriBuilder uriBuilder, String type, Long categoryId, String from, String to) {
        uriBuilder.path("/api/operations");
        if (type != null) {
            uriBuilder.queryParam("type", type);
        }
        if (categoryId != null) {
            uriBuilder.queryParam("categoryId", categoryId);
        }
        if (from != null) {
            uriBuilder.queryParam("from", from);
        }
        if (to != null) {
            uriBuilder.queryParam("to", to);
        }
        return uriBuilder.build();
    }

    private ResponseEntity<String> get(String path, Long userId) {
        return operationsRestClient.get()
                .uri(path)
                .header("X-User-Id", String.valueOf(userId))
                .retrieve()
                .toEntity(String.class);
    }

    private ResponseEntity<String> post(String path, Long userId, String body) {
        return operationsRestClient.post()
                .uri(path)
                .header("X-User-Id", String.valueOf(userId))
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    private ResponseEntity<String> put(String path, Long userId, String body) {
        return operationsRestClient.put()
                .uri(path)
                .header("X-User-Id", String.valueOf(userId))
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    private ResponseEntity<String> delete(String path, Long userId) {
        return operationsRestClient.delete()
                .uri(path)
                .header("X-User-Id", String.valueOf(userId))
                .retrieve()
                .toEntity(String.class);
    }
}
