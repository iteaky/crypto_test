package com.test.task.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.test.task.infrastructure.db.PricePointRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for crypto endpoints.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class CryptoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PricePointRepository repository;

    /**
     * Verifies CSV ingestion on startup.
     */
    @Test
    void csvIngestionLoadsPricePoints() {
        Assertions.assertThat(repository.count()).isEqualTo(6);
    }

    /**
     * Verifies normalized ranges are returned and sorted.
     */
    @Test
    void getAllNormalizedRangesReturnsSorted() throws Exception {
        mockMvc.perform(get("/api/cryptos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].symbol", is("BTC")))
                .andExpect(jsonPath("$[1].symbol", is("ETH")));
    }

    /**
     * Verifies normalized ranges respect date filters.
     */
    @Test
    void getAllNormalizedRangesWithRangeReturnsValues() throws Exception {
        mockMvc.perform(get("/api/cryptos")
                        .param("from", "2022-01-01T00:00:00Z")
                        .param("to", "2022-01-02T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    /**
     * Verifies invalid time range returns 400.
     */
    @Test
    void getAllNormalizedRangesRejectsInvalidRange() throws Exception {
        mockMvc.perform(get("/api/cryptos")
                        .param("from", "2022-01-03T00:00:00Z")
                        .param("to", "2022-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")));
    }

    /**
     * Verifies crypto stats endpoint returns values.
     */
    @Test
    void getCryptoStatsReturnsValues() throws Exception {
        mockMvc.perform(get("/api/cryptos/BTC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol", is("BTC")))
                .andExpect(jsonPath("$.minPrice", is(90.0)))
                .andExpect(jsonPath("$.maxPrice", is(110.0)));
    }

    /**
     * Verifies unknown symbol returns 404.
     */
    @Test
    void getCryptoStatsRejectsUnknownSymbol() throws Exception {
        mockMvc.perform(get("/api/cryptos/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("CRYPTO_NOT_SUPPORTED")));
    }

    /**
     * Verifies highest-range endpoint returns the top crypto.
     */
    @Test
    void getHighestRangeForDayReturnsTopCrypto() throws Exception {
        mockMvc.perform(get("/api/cryptos/highest-range")
                        .param("date", "2022-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol", is("ETH")));
    }

    /**
     * Verifies missing data for date returns 404.
     */
    @Test
    void getHighestRangeForDayReturnsNotFoundForMissingDate() throws Exception {
        mockMvc.perform(get("/api/cryptos/highest-range")
                        .param("date", "2022-02-01"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NO_DATA_FOR_DATE")));
    }
}
