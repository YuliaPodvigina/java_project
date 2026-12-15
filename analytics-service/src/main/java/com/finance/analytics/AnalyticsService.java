package com.finance.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private final OperationsClient operationsClient;

    public AnalyticsService(OperationsClient operationsClient) {
        this.operationsClient = operationsClient;
    }

    public StatsDto stats(Long userId, LocalDate from, LocalDate to) {
        LocalDate fromDate = from != null ? from : LocalDate.now().withDayOfMonth(1);
        LocalDate toDate = to != null ? to : LocalDate.now();
        List<OperationDto> operations = operationsClient.findOperations(userId, fromDate, toDate);

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        Map<String, CategoryStatDto> byCategory = new LinkedHashMap<>();

        for (OperationDto operation : operations) {
            if ("INCOME".equals(operation.type())) {
                income = income.add(operation.amount());
            } else if ("EXPENSE".equals(operation.type())) {
                expense = expense.add(operation.amount());
                String key = operation.categoryId() == null
                        ? "none"
                        : String.valueOf(operation.categoryId());
                CategoryStatDto current = byCategory.get(key);
                if (current == null) {
                    current = new CategoryStatDto(
                            operation.categoryId(),
                            operation.categoryName() == null ? "Без категории" : operation.categoryName(),
                            BigDecimal.ZERO
                    );
                }
                byCategory.put(key, new CategoryStatDto(
                        current.categoryId(),
                        current.categoryName(),
                        current.expenseTotal().add(operation.amount())
                ));
            }
        }

        return new StatsDto(
                fromDate,
                toDate,
                income,
                expense,
                income.subtract(expense),
                operations.size(),
                new ArrayList<>(byCategory.values())
        );
    }

    public BalanceDto balance(Long userId, LocalDate from, LocalDate to) {
        StatsDto stats = stats(userId, from, to);
        return new BalanceDto(stats.from(), stats.to(), stats.balance());
    }
}
