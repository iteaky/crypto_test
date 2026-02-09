package com.test.task.web;

import com.test.task.application.CryptoRecommendationService;
import com.test.task.domain.CryptoStats;
import com.test.task.domain.NormalizedRange;
import com.test.task.web.error.BadRequestException;
import com.test.task.web.error.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API endpoints for crypto recommendations.
 */
@RestController
@RequestMapping("/api/cryptos")
@Validated
public class CryptoController {

    private final CryptoRecommendationService service;

    public CryptoController(CryptoRecommendationService service) {
        this.service = service;
    }

    /**
     * Lists cryptos by normalized range.
     */
    @Operation(summary = "List cryptos sorted by normalized range")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Normalized ranges returned", content = @Content(
                    examples = @ExampleObject(value = "[" +
                            "{\"symbol\":\"ETH\",\"normalizedRange\":0.63838101}," +
                            "{\"symbol\":\"BTC\",\"normalizedRange\":0.43412110}" +
                            "]"))),
            @ApiResponse(responseCode = "404", description = "No data for range", content = @Content(
                    schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<NormalizedRange>> getAllNormalizedRanges(
            @Parameter(description = "Start time in ISO-8601", example = "2022-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @Parameter(description = "End time in ISO-8601", example = "2022-01-31T23:59:59Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to
    ) {
        validateRange(from, to);
        return ResponseEntity.ok(service.getNormalizedRanges(toInstant(from), toInstant(to)));
    }

    /**
     * Returns stats for a single symbol.
     */
    @Operation(summary = "Get oldest, newest, min, and max for a crypto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Crypto stats returned", content = @Content(
                    examples = @ExampleObject(value = "{" +
                            "\"symbol\":\"BTC\"," +
                            "\"oldest\":{\"timestamp\":\"2022-01-01T00:00:00Z\",\"price\":46813.21}," +
                            "\"newest\":{\"timestamp\":\"2022-01-31T23:00:00Z\",\"price\":38415.79}," +
                            "\"minPrice\":33276.59," +
                            "\"maxPrice\":47722.66," +
                            "\"normalizedRange\":0.4346" +
                            "}"))),
            @ApiResponse(responseCode = "404", description = "Crypto not supported", content = @Content(
                    schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{symbol}")
    public ResponseEntity<CryptoStats> getCryptoStats(
            @PathVariable @NotBlank String symbol,
            @Parameter(description = "Start time in ISO-8601", example = "2022-01-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @Parameter(description = "End time in ISO-8601", example = "2022-01-31T23:59:59Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to
    ) {
        validateRange(from, to);
        return ResponseEntity.ok(service.getCryptoStats(symbol.toUpperCase(), toInstant(from), toInstant(to)));
    }

    /**
     * Picks the top crypto for a date.
     */
    @Operation(summary = "Get crypto with highest normalized range for a day")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily top crypto returned", content = @Content(
                    examples = @ExampleObject(value = "{\"symbol\":\"BTC\",\"normalizedRange\":0.22222222}"))),
            @ApiResponse(responseCode = "404", description = "No data for date", content = @Content(
                    schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/highest-range")
    public ResponseEntity<NormalizedRange> getHighestRangeForDay(
            @Parameter(description = "UTC date in ISO-8601 format", example = "2022-01-01")
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(service.getHighestNormalizedRangeForDay(date));
    }

    /**
     * Returns supported symbols.
     */
    @Operation(summary = "List supported crypto symbols")
    @GetMapping("/supported")
    public ResponseEntity<List<String>> getSupported() {
        return ResponseEntity.ok(service.getSupportedSymbols());
    }

    /**
     * Validates date range arguments.
     */
    private void validateRange(OffsetDateTime from, OffsetDateTime to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("from must be before to");
        }
    }

    /**
     * Converts OffsetDateTime to Instant.
     */
    private Instant toInstant(OffsetDateTime value) {
        return value == null ? null : value.toInstant();
    }
}
