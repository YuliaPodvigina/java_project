package com.finance.analytics;

import java.math.BigDecimal;

public record CategoryStatDto(Long categoryId, String categoryName, BigDecimal expenseTotal) {
}
