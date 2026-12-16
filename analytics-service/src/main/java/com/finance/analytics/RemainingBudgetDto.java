package com.finance.analytics;

import java.math.BigDecimal;

public record RemainingBudgetDto(
        int year,
        int month,
        BigDecimal budget,
        BigDecimal expenses,
        BigDecimal remaining
) {
}
