package com.test.task.domain;

import java.math.BigDecimal;

/**
 * Aggregated statistics for a crypto symbol in a time range.
 */
public record CryptoStats(
        String symbol,
        PricePointView oldest,
        PricePointView newest,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal normalizedRange
) {
}
