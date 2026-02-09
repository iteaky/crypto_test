package com.test.task.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Read-only projection of a price point used in API responses.
 */
public record PricePointView(
        Instant timestamp,
        BigDecimal price
) {
}
