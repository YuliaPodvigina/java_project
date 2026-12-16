package com.finance.analytics;

import java.math.BigDecimal;

public record BudgetDto(int year, int month, BigDecimal amount) {
}
