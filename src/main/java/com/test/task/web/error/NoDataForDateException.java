package com.test.task.web.error;

import java.time.LocalDate;

/**
 * Thrown when no data exists for a requested date.
 */
public class NoDataForDateException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param date requested date
     */
    public NoDataForDateException(LocalDate date) {
        super("No data available for date: " + date);
    }
}
