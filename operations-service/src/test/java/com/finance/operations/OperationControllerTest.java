package com.finance.operations;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class OperationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void missingUserHeaderIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/operations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crudAndFiltersWorkForCurrentUserOnly() throws Exception {
        MvcResult categoryResult = mockMvc.perform(post("/api/categories")
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Еда"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long categoryId = objectMapper.readTree(categoryResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult expenseResult = mockMvc.perform(post("/api/operations")
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1500.50,"date":"2026-12-01","categoryId":%d,"comment":"Обед","type":"EXPENSE"}
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(1500.50))
                .andExpect(jsonPath("$.categoryName").value("Еда"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andReturn();
        long expenseId = objectMapper.readTree(expenseResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/operations")
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":80000,"date":"2026-12-05","comment":"Зарплата","type":"INCOME"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/operations")
                        .header("X-User-Id", "1")
                        .param("type", "EXPENSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].comment").value("Обед"));

        mockMvc.perform(get("/api/operations")
                        .header("X-User-Id", "1")
                        .param("from", "2026-12-05")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("INCOME"));

        mockMvc.perform(get("/api/operations").header("X-User-Id", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(put("/api/operations/" + expenseId)
                        .header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1,"date":"2026-12-01","type":"EXPENSE"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/operations/" + expenseId)
                        .header("X-User-Id", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":1600,"date":"2026-12-01","categoryId":%d,"comment":"Ужин","type":"EXPENSE"}
                                """.formatted(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").value("Ужин"));

        mockMvc.perform(delete("/api/operations/" + expenseId).header("X-User-Id", "1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/operations").header("X-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
