package com.finance.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BalanceDto(LocalDate from, LocalDate to, BigDecimal balance) {
}
