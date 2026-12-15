package com.finance.users;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 64) String login,
        @NotBlank @Size(min = 6, max = 72) String password,
        @NotBlank @Size(min = 1, max = 120) String displayName
) {
}
