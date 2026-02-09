package com.test.task.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.test.task.application.CryptoRecommendationService;
import com.test.task.domain.CryptoStats;
import com.test.task.domain.NormalizedRange;
import com.test.task.domain.PricePointView;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web MVC tests for crypto controller.
 */
@WebMvcTest(controllers = CryptoController.class)
@AutoConfigureMockMvc(addFilters = false)
class CryptoControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CryptoRecommendationService service;

    /**
     * Verifies normalized ranges are returned by the controller.
     */
    @Test
    void returnsNormalizedRanges() throws Exception {
        when(service.getNormalizedRanges(null, null)).thenReturn(List.of(
                new NormalizedRange("BTC", new BigDecimal("0.2"))
        ));

        mockMvc.perform(get("/api/cryptos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("BTC"));
    }

    /**
     * Verifies crypto stats response structure.
     */
    @Test
    void returnsCryptoStats() throws Exception {
        CryptoStats stats = new CryptoStats(
                "BTC",
                new PricePointView(Instant.parse("2022-01-01T00:00:00Z"), new BigDecimal("100")),
                new PricePointView(Instant.parse("2022-01-02T00:00:00Z"), new BigDecimal("110")),
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("0.1")
        );
        when(service.getCryptoStats("BTC", null, null)).thenReturn(stats);

        mockMvc.perform(get("/api/cryptos/BTC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("BTC"));
    }

    /**
     * Verifies highest-range endpoint response.
     */
    @Test
    void returnsHighestRangeForDay() throws Exception {
        when(service.getHighestNormalizedRangeForDay(LocalDate.of(2022, 1, 1)))
                .thenReturn(new NormalizedRange("BTC", new BigDecimal("0.2")));

        mockMvc.perform(get("/api/cryptos/highest-range").param("date", "2022-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("BTC"));
    }

    /**
     * Verifies invalid time range is rejected.
     */
    @Test
    void rejectsInvalidRange() throws Exception {
        mockMvc.perform(get("/api/cryptos")
                        .param("from", "2022-01-02T00:00:00Z")
                        .param("to", "2022-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest());
    }
}
