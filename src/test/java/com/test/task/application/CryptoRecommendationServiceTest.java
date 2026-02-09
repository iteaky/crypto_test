package com.test.task.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.test.task.domain.CryptoRange;
import com.test.task.domain.NormalizedRange;
import com.test.task.domain.PricePoint;
import com.test.task.infrastructure.db.PricePointRepository;
import com.test.task.web.error.CryptoNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

/**
 * Unit tests for crypto recommendation service.
 */
@ExtendWith(MockitoExtension.class)
class CryptoRecommendationServiceTest {

    @Mock
    private PricePointRepository repository;

    @InjectMocks
    private CryptoRecommendationService service;

    /**
     * Verifies normalized ranges are sorted descending.
     */
    @Test
    void getNormalizedRangesSortsDescending() {
        when(repository.findRanges(any(Instant.class), any(Instant.class))).thenReturn(List.of(
                new CryptoRange("BTC", new BigDecimal("90"), new BigDecimal("110")),
                new CryptoRange("ETH", new BigDecimal("10"), new BigDecimal("12"))
        ));

        List<NormalizedRange> ranges = service.getNormalizedRanges(null, null);

        assertThat(ranges).hasSize(2);
        assertThat(ranges.get(0).symbol()).isEqualTo("BTC");
        assertThat(ranges.get(1).symbol()).isEqualTo("ETH");
    }

    /**
     * Verifies unknown symbols raise an exception.
     */
    @Test
    void getCryptoStatsThrowsForUnknownSymbol() {
        when(repository.existsBySymbol("UNKNOWN")).thenReturn(false);

        assertThatThrownBy(() -> service.getCryptoStats("UNKNOWN", null, null))
                .isInstanceOf(CryptoNotFoundException.class);
    }

    /**
     * Verifies normalized range calculation in stats response.
     */
    @Test
    void getCryptoStatsReturnsNormalizedRange() {
        Instant time = Instant.parse("2022-01-01T00:00:00Z");
        PricePoint oldest = new PricePoint("BTC", time, new BigDecimal("90"));
        PricePoint newest = new PricePoint("BTC", time.plusSeconds(3600), new BigDecimal("110"));
        when(repository.existsBySymbol("BTC")).thenReturn(true);
        when(repository.findRangeForSymbol(eq("BTC"), any(Instant.class), any(Instant.class)))
                .thenReturn(Optional.of(new CryptoRange("BTC", new BigDecimal("90"), new BigDecimal("110"))));
        when(repository.findOldestForSymbol(eq("BTC"), any(Instant.class), any(Instant.class), eq(PageRequest.of(0, 1))))
                .thenReturn(List.of(oldest));
        when(repository.findNewestForSymbol(eq("BTC"), any(Instant.class), any(Instant.class), eq(PageRequest.of(0, 1))))
                .thenReturn(List.of(newest));

        var stats = service.getCryptoStats("BTC", null, null);

        assertThat(stats.normalizedRange()).isEqualByComparingTo(new BigDecimal("0.22222222"));
    }

    /**
     * Verifies the daily highest normalized range selection.
     */
    @Test
    void getHighestNormalizedRangeForDayReturnsBestSymbol() {
        LocalDate date = LocalDate.of(2022, 1, 1);
        Instant start = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        when(repository.findRangesBetween(start, end)).thenReturn(List.of(
                new CryptoRange("BTC", new BigDecimal("90"), new BigDecimal("110")),
                new CryptoRange("ETH", new BigDecimal("10"), new BigDecimal("12"))
        ));

        NormalizedRange best = service.getHighestNormalizedRangeForDay(date);

        assertThat(best.symbol()).isEqualTo("BTC");
    }

    /**
     * Verifies supported symbols are sorted.
     */
    @Test
    void getSupportedSymbolsReturnsSortedList() {
        when(repository.findDistinctSymbols()).thenReturn(List.of("ETH", "BTC"));

        List<String> symbols = service.getSupportedSymbols();

        assertThat(symbols).containsExactly("BTC", "ETH");
    }
}
