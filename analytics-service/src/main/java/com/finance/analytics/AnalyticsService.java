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
    private final MonthlyBudgetRepository budgetRepository;

    public AnalyticsService(OperationsClient operationsClient, MonthlyBudgetRepository budgetRepository) {
        this.operationsClient = operationsClient;
        this.budgetRepository = budgetRepository;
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

    public BudgetDto getBudget(Long userId, int year, int month) {
        MonthlyBudget budget = budgetRepository.findByUserIdAndYearAndMonth(userId, year, month)
                .orElse(null);
        if (budget == null) {
            return new BudgetDto(year, month, null);
        }
        return new BudgetDto(budget.getYear(), budget.getMonth(), budget.getAmount());
    }

    public BudgetDto saveBudget(Long userId, BudgetRequest request) {
        MonthlyBudget budget = budgetRepository
                .findByUserIdAndYearAndMonth(userId, request.year(), request.month())
                .orElseGet(MonthlyBudget::new);
        budget.setUserId(userId);
        budget.setYear(request.year());
        budget.setMonth(request.month());
        budget.setAmount(request.amount());
        budgetRepository.save(budget);
        return new BudgetDto(budget.getYear(), budget.getMonth(), budget.getAmount());
    }

    public RemainingBudgetDto remaining(Long userId, int year, int month) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
        StatsDto stats = stats(userId, from, to);
        BudgetDto budget = getBudget(userId, year, month);
        BigDecimal remaining = null;
        if (budget.amount() != null) {
            remaining = budget.amount().subtract(stats.expenseTotal());
        }
        return new RemainingBudgetDto(year, month, budget.amount(), stats.expenseTotal(), remaining);
    }
}
