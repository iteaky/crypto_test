package com.test.task.infrastructure.csv;

import com.test.task.config.AppProperties;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Loads crypto price CSV files into the database on startup.
 */
@Component
public class CsvPriceLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CsvPriceLoader.class);

    private final AppProperties properties;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Creates the loader.
     *
     * @param properties app properties
     * @param jdbcTemplate JDBC template
     */
    public CsvPriceLoader(AppProperties properties, JdbcTemplate jdbcTemplate) {
        this.properties = properties;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Loads all CSV files and persists them to the database.
     *
     * @param args application arguments
     */
    @Override
    public void run(ApplicationArguments args) {
        Path folder = Path.of(properties.getData().getPricesPath());
        if (!Files.exists(folder)) {
            throw new IllegalStateException("Prices folder not found: " + folder.toAbsolutePath());
        }

        if (properties.getData().isReloadOnStartup()) {
            jdbcTemplate.update("delete from price_points");
        }

        List<Path> files;
        try (var stream = Files.list(folder)) {
            files = stream
                    .filter(path -> path.getFileName().toString().endsWith(".csv"))
                    .sorted()
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to scan prices folder", ex);
        }

        int total = 0;
        for (Path file : files) {
            total += loadFile(file);
        }
        log.info("Loaded {} price points from {} files", total, files.size());
    }

    /**
     * Loads a single CSV file into the database.
     *
     * @param file CSV file path
     * @return number of inserted rows
     */
    private int loadFile(Path file) {
        List<Object[]> batch = new ArrayList<>();
        int batchSize = properties.getData().getBatchSize();
        int count = 0;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            CSVParser parser = CSVFormat.DEFAULT
                    .builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .build()
                    .parse(reader);

            for (CSVRecord record : parser) {
                long timestamp = Long.parseLong(record.get("timestamp"));
                String symbol = record.get("symbol").trim().toUpperCase();
                BigDecimal price = new BigDecimal(record.get("price"));
                batch.add(new Object[]{symbol, Timestamp.from(Instant.ofEpochMilli(timestamp)), price});
                if (batch.size() >= batchSize) {
                    count += insertBatch(batch);
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
                count += insertBatch(batch);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load CSV file: " + file, ex);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Invalid CSV format in file: " + file, ex);
        }

        log.info("Loaded {} price points from {}", count, file.getFileName());
        return count;
    }

    /**
     * Inserts a batch of price points.
     *
     * @param batch parameter batch
     * @return number of inserted rows
     */
    private int insertBatch(List<Object[]> batch) {
        int[] results = jdbcTemplate.batchUpdate(
                "insert into price_points(symbol, ts, price) values (?, ?, ?)",
                batch
        );
        int count = 0;
        for (int result : results) {
            count += result;
        }
        return count;
    }
}
