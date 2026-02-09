package com.test.task.infrastructure.db;

import com.test.task.domain.CryptoRange;
import com.test.task.domain.PricePoint;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for accessing price points stored in the database.
 */
public interface PricePointRepository extends JpaRepository<PricePoint, Long> {

    /**
     * Returns a list of distinct crypto symbols stored in the database.
     *
     * @return list of supported symbols
     */
    @Query("select distinct p.symbol from PricePoint p")
    List<String> findDistinctSymbols();

    /**
     * Checks if a symbol exists.
     *
     * @param symbol crypto symbol
     * @return true if present
     */
    boolean existsBySymbol(String symbol);

    /**
     * Finds min and max prices per symbol within a time range.
     *
     * @param from lower bound inclusive
     * @param to upper bound inclusive
     * @return ranges for each symbol
     */
    @Query("""
            select new com.test.task.domain.CryptoRange(p.symbol, min(p.price), max(p.price))
            from PricePoint p
            where p.timestamp >= :from
              and p.timestamp <= :to
            group by p.symbol
            """)
    List<CryptoRange> findRanges(@Param("from") Instant from, @Param("to") Instant to);

    /**
     * Finds min and max price for a symbol within a time range.
     *
     * @param symbol crypto symbol
     * @param from lower bound inclusive
     * @param to upper bound inclusive
     * @return range, if present
     */
    @Query("""
            select new com.test.task.domain.CryptoRange(p.symbol, min(p.price), max(p.price))
            from PricePoint p
            where p.symbol = :symbol
              and p.timestamp >= :from
              and p.timestamp <= :to
            group by p.symbol
            """)
    Optional<CryptoRange> findRangeForSymbol(
            @Param("symbol") String symbol,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    /**
     * Finds the oldest price point for a symbol within a time range.
     *
     * @param symbol crypto symbol
     * @param from lower bound inclusive
     * @param to upper bound inclusive
     * @param pageable page request with size 1
     * @return list with at most one element
     */
    @Query("""
            select p from PricePoint p
            where p.symbol = :symbol
              and p.timestamp >= :from
              and p.timestamp <= :to
            order by p.timestamp asc
            """)
    List<PricePoint> findOldestForSymbol(
            @Param("symbol") String symbol,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );

    /**
     * Finds the newest price point for a symbol within a time range.
     *
     * @param symbol crypto symbol
     * @param from lower bound inclusive
     * @param to upper bound inclusive
     * @param pageable page request with size 1
     * @return list with at most one element
     */
    @Query("""
            select p from PricePoint p
            where p.symbol = :symbol
              and p.timestamp >= :from
              and p.timestamp <= :to
            order by p.timestamp desc
            """)
    List<PricePoint> findNewestForSymbol(
            @Param("symbol") String symbol,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );

    /**
     * Finds min and max prices per symbol within a mandatory time range.
     *
     * @param from lower bound inclusive
     * @param to upper bound exclusive
     * @return ranges for each symbol
     */
    @Query("""
            select new com.test.task.domain.CryptoRange(p.symbol, min(p.price), max(p.price))
            from PricePoint p
            where p.timestamp >= :from and p.timestamp < :to
            group by p.symbol
            """)
    List<CryptoRange> findRangesBetween(@Param("from") Instant from, @Param("to") Instant to);
}
