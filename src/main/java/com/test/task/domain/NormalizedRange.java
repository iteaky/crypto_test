package com.test.task.domain;

import java.math.BigDecimal;

/**
 * Normalized range value for a crypto symbol.
 */
public record NormalizedRange(
        String symbol,
        BigDecimal normalizedRange
) {
}
