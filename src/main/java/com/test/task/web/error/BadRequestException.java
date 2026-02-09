package com.test.task.web.error;

/**
 * Thrown when input parameters are invalid.
 */
public class BadRequestException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message error message
     */
    public BadRequestException(String message) {
        super(message);
    }
}
