package com.finance.operations;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record OperationRequest(
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate date,
        Long categoryId,
        @Size(max = 300) String comment,
        @NotNull OperationType type
) {
}
