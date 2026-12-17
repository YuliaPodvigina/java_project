package com.finance.operations;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OperationDto(
        Long id,
        BigDecimal amount,
        LocalDate date,
        Long categoryId,
        String categoryName,
        String comment,
        OperationType type
) {
}
