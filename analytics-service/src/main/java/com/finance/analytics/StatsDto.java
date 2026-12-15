package com.finance.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StatsDto(
        LocalDate from,
        LocalDate to,
        BigDecimal incomeTotal,
        BigDecimal expenseTotal,
        BigDecimal balance,
        int operationCount,
        List<CategoryStatDto> byCategory
) {
}
