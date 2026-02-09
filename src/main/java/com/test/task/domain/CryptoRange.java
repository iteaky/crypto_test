package com.test.task.domain;

import java.math.BigDecimal;

/**
 * Represents the minimum and maximum price for a crypto symbol.
 */
public record CryptoRange(
        String symbol,
        BigDecimal minPrice,
        BigDecimal maxPrice
) {
}
