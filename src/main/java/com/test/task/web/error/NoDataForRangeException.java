package com.test.task.web.error;

import java.time.Instant;

/**
 * Thrown when no data exists for a requested range.
 */
public class NoDataForRangeException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param from optional range start
     * @param to optional range end
     */
    public NoDataForRangeException(Instant from, Instant to) {
        super("No data available for range: from=" + from + ", to=" + to);
    }
}
