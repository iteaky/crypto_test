package com.test.task.web.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Maps domain and validation exceptions to standardized error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles unknown crypto symbols.
     *
     * @param ex exception
     * @param request http request
     * @return error response
     */
    @ExceptionHandler(CryptoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCryptoNotFound(
            CryptoNotFoundException ex,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                        "CRYPTO_NOT_SUPPORTED",
                        ex.getMessage(),
                        "Use /api/cryptos/supported to list available symbols",
                        OffsetDateTime.now(),
                        request.getRequestURI()
                ));
    }

    /**
     * Handles missing data for requested date.
     *
     * @param ex exception
     * @param request http request
     * @return error response
     */
    @ExceptionHandler(NoDataForDateException.class)
    public ResponseEntity<ErrorResponse> handleNoDataForDate(
            NoDataForDateException ex,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                        "NO_DATA_FOR_DATE",
                        ex.getMessage(),
                        "Choose a date within the dataset",
                        OffsetDateTime.now(),
                        request.getRequestURI()
                ));
    }

    /**
     * Handles missing data for requested range.
     *
     * @param ex exception
     * @param request http request
     * @return error response
     */
    @ExceptionHandler(NoDataForRangeException.class)
    public ResponseEntity<ErrorResponse> handleNoDataForRange(
            NoDataForRangeException ex,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(
                        "NO_DATA_FOR_RANGE",
                        ex.getMessage(),
                        "Check the provided time range",
                        OffsetDateTime.now(),
                        request.getRequestURI()
                ));
    }

    /**
     * Handles invalid input parameters.
     *
     * @param ex exception
     * @param request http request
     * @return error response
     */
    @ExceptionHandler({
            BadRequestException.class,
            MethodArgumentNotValidException.class,
            BindException.class,
            MethodArgumentTypeMismatchException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        "BAD_REQUEST",
                        ex.getMessage(),
                        "Validate request parameters",
                        OffsetDateTime.now(),
                        request.getRequestURI()
                ));
    }

    /**
     * Handles unanticipated errors.
     *
     * @param ex exception
     * @param request http request
     * @return error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception ex,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of(
                        "INTERNAL_ERROR",
                        "Unexpected error",
                        ex.getMessage(),
                        OffsetDateTime.now(),
                        request.getRequestURI()
                ));
    }
}
