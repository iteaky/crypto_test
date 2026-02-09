package com.test.task.web.error;

import java.time.OffsetDateTime;

/**
 * Standardized error response for API failures.
 */
public record ErrorResponse(
        String code,
        String message,
        String details,
        OffsetDateTime timestamp,
        String path
) {

    /**
     * Creates a new error response.
     *
     * @param code error code
     * @param message user-facing message
     * @param details additional details
     * @param timestamp error timestamp
     * @param path request path
     * @return error response
     */
    public static ErrorResponse of(
            String code,
            String message,
            String details,
            OffsetDateTime timestamp,
            String path
    ) {
        return new ErrorResponse(code, message, details, timestamp, path);
    }
}
