package com.finance.analytics;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final AnalyticsService analyticsService;

    public BudgetController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public BudgetDto getBudget(
            @RequestAttribute("userId") Long userId,
            @RequestParam int year,
            @RequestParam int month
    ) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Некорректный месяц");
        }

        return analyticsService.getBudget(userId, year, month);
    }

    @PutMapping
    public BudgetDto saveBudget(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody BudgetRequest request
    ) {
        return analyticsService.saveBudget(userId, request);
    }

    @GetMapping("/remaining")
    public RemainingBudgetDto remaining(
            @RequestAttribute("userId") Long userId,
            @RequestParam int year,
            @RequestParam int month
    ) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Некорректный месяц");
        }
        return analyticsService.remaining(userId, year, month);
    }
}