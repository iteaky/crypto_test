package com.test.task.application;

import com.test.task.domain.CryptoRange;
import com.test.task.domain.CryptoStats;
import com.test.task.domain.NormalizedRange;
import com.test.task.domain.PricePoint;
import com.test.task.domain.PricePointView;
import com.test.task.infrastructure.db.PricePointRepository;
import com.test.task.web.error.CryptoNotFoundException;
import com.test.task.web.error.NoDataForDateException;
import com.test.task.web.error.NoDataForRangeException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * Core use cases for crypto recommendation queries.
 */
@Service
public class CryptoRecommendationService {

    private static final int PAGE_SIZE = 1;
    private static final Instant MIN_INSTANT = Instant.EPOCH;
    private static final Instant MAX_INSTANT = Instant.parse("9999-12-31T23:59:59.999Z");

    private final PricePointRepository repository;

    /**
     * Creates the service.
     *
     * @param repository repository for price points
     */
    public CryptoRecommendationService(PricePointRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns cryptos sorted by normalized range.
     */
    @Cacheable(
            cacheNames = "cryptoRanges",
            key = "T(java.util.Objects).toString(#from, '') + ':' + T(java.util.Objects).toString(#to, '')"
    )
    public List<NormalizedRange> getNormalizedRanges(Instant from, Instant to) {
        Instant fromBound = from == null ? MIN_INSTANT : from;
        Instant toBound = to == null ? MAX_INSTANT : to;
        List<CryptoRange> ranges = repository.findRanges(fromBound, toBound);
        if (ranges.isEmpty()) {
            throw new NoDataForRangeException(from, to);
        }
        return ranges.stream()
                .map(this::toNormalizedRange)
                .sorted(Comparator.comparing(NormalizedRange::normalizedRange).reversed())
                .toList();
    }

    /**
     * Returns stats for a symbol.
     */
    @Cacheable(
            cacheNames = "cryptoStats",
            key = "#symbol + ':' + T(java.util.Objects).toString(#from, '') + ':' + T(java.util.Objects).toString(#to, '')"
    )
    public CryptoStats getCryptoStats(String symbol, Instant from, Instant to) {
        if (!repository.existsBySymbol(symbol)) {
            throw new CryptoNotFoundException(symbol);
        }

        Instant fromBound = from == null ? MIN_INSTANT : from;
        Instant toBound = to == null ? MAX_INSTANT : to;

        Optional<CryptoRange> range = repository.findRangeForSymbol(symbol, fromBound, toBound);
        if (range.isEmpty()) {
            throw new NoDataForRangeException(from, to);
        }

        PricePoint oldest = repository.findOldestForSymbol(symbol, fromBound, toBound, PageRequest.of(0, PAGE_SIZE))
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoDataForRangeException(from, to));
        PricePoint newest = repository.findNewestForSymbol(symbol, fromBound, toBound, PageRequest.of(0, PAGE_SIZE))
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoDataForRangeException(from, to));

        CryptoRange cryptoRange = range.get();
        BigDecimal normalized = normalizeRange(cryptoRange.minPrice(), cryptoRange.maxPrice());

        return new CryptoStats(
                symbol,
                new PricePointView(oldest.getTimestamp(), oldest.getPrice()),
                new PricePointView(newest.getTimestamp(), newest.getPrice()),
                cryptoRange.minPrice(),
                cryptoRange.maxPrice(),
                normalized
        );
    }

    /**
     * Returns the top crypto for a day.
     */
    @Cacheable(cacheNames = "dailyBest", key = "#date.toString()")
    public NormalizedRange getHighestNormalizedRangeForDay(LocalDate date) {
        Instant start = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<CryptoRange> ranges = repository.findRangesBetween(start, end);
        return ranges.stream()
                .map(this::toNormalizedRange)
                .filter(range -> range.normalizedRange().compareTo(BigDecimal.ZERO) >= 0)
                .max(Comparator.comparing(NormalizedRange::normalizedRange))
                .orElseThrow(() -> new NoDataForDateException(date));
    }

    /**
     * Lists supported symbols.
     */
    @Cacheable(cacheNames = "supportedSymbols")
    public List<String> getSupportedSymbols() {
        return repository.findDistinctSymbols().stream()
                .filter(Objects::nonNull)
                .sorted()
                .toList();
    }

    /**
     * Converts a min/max range to normalized range.
     */
    private NormalizedRange toNormalizedRange(CryptoRange range) {
        BigDecimal normalized = normalizeRange(range.minPrice(), range.maxPrice());
        return new NormalizedRange(range.symbol(), normalized);
    }

    /**
     * Calculates (max - min) / min.
     */
    private BigDecimal normalizeRange(BigDecimal min, BigDecimal max) {
        if (min.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return max.subtract(min)
                .divide(min, 8, RoundingMode.HALF_UP);
    }
}
