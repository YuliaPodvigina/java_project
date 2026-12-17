package com.finance.analytics;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OperationsClient operationsClient;

    @Test
    void missingUserHeaderIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void statsBalanceAndRemainingBudget() throws Exception {
        when(operationsClient.findOperations(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(
                        new OperationDto(
                                1L,
                                new BigDecimal("80000.00"),
                                LocalDate.of(2026, 12, 5),
                                null,
                                null,
                                "Зарплата",
                                "INCOME"
                        ),
                        new OperationDto(
                                2L,
                                new BigDecimal("15000.00"),
                                LocalDate.of(2026, 12, 10),
                                10L,
                                "Еда",
                                "Продукты",
                                "EXPENSE"
                        )
                ));

        mockMvc.perform(get("/api/stats")
                        .header("X-User-Id", "1")
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incomeTotal").value(80000.00))
                .andExpect(jsonPath("$.expenseTotal").value(15000.00))
                .andExpect(jsonPath("$.balance").value(65000.00))
                .andExpect(jsonPath("$.operationCount").value(2))
                .andExpect(jsonPath("$.byCategory[0].categoryName").value("Еда"));

        mockMvc.perform(get("/api/stats/balance")
                        .header("X-User-Id", "1")
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(65000.00));

        mockMvc.perform(put("/api/budgets")
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"year":2026,"month":12,"amount":40000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(40000));

        mockMvc.perform(get("/api/budgets/remaining")
                        .header("X-User-Id", "1")
                        .param("year", "2026")
                        .param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(40000))
                .andExpect(jsonPath("$.expenses").value(15000.00))
                .andExpect(jsonPath("$.remaining").value(25000.00));
    }
}
