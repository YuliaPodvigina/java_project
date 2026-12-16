package com.finance.users;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(min = 1, max = 120) String displayName,
        @Size(min = 6, max = 72) String password
) {
}
