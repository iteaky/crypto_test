package com.test.task.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Persistent entity representing a single price point for a crypto symbol.
 */
@Entity
@Table(name = "price_points")
public class PricePoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "symbol", nullable = false, length = 12)
    private String symbol;

    @Column(name = "ts", nullable = false)
    private Instant timestamp;

    @Column(name = "price", nullable = false, precision = 18, scale = 8)
    private BigDecimal price;

    /**
     * Default constructor for JPA.
     */
    protected PricePoint() {
    }

    /**
     * Creates a new price point.
     *
     * @param symbol crypto symbol (e.g. BTC)
     * @param timestamp timestamp of the price in UTC
     * @param price price value in USD
     */
    public PricePoint(String symbol, Instant timestamp, BigDecimal price) {
        this.symbol = symbol;
        this.timestamp = timestamp;
        this.price = price;
    }

    /**
     * Returns the database identifier.
     *
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the crypto symbol.
     *
     * @return symbol
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Returns the timestamp of this price point.
     *
     * @return timestamp in UTC
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the price value.
     *
     * @return price
     */
    public BigDecimal getPrice() {
        return price;
    }
}
