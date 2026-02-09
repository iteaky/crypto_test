package com.test.task.web.error;

/**
 * Thrown when a requested crypto symbol is not supported.
 */
public class CryptoNotFoundException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param symbol requested symbol
     */
    public CryptoNotFoundException(String symbol) {
        super("Crypto symbol not supported: " + symbol);
    }
}
