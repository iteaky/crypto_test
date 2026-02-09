package com.test.task.infrastructure.csv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.test.task.config.AppProperties;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.mockito.Mockito;

/**
 * Unit tests for CSV price loader.
 */
class CsvPriceLoaderTest {

    @TempDir
    Path tempDir;

    /**
     * Verifies CSV rows are batched into inserts.
     */
    @Test
    void loadsCsvFilesIntoDatabase() throws Exception {
        Path csv = tempDir.resolve("BTC_values.csv");
        Files.writeString(csv,
                "timestamp,symbol,price\n" +
                        "1641009600000,BTC,100.00\n" +
                        "1641013200000,BTC,110.00\n",
                StandardCharsets.UTF_8);

        AppProperties properties = new AppProperties();
        properties.getData().setPricesPath(tempDir.toString());
        properties.getData().setReloadOnStartup(true);
        properties.getData().setBatchSize(10);

        JdbcTemplate jdbcTemplate = Mockito.mock(JdbcTemplate.class);
        when(jdbcTemplate.update(anyString())).thenReturn(1);
        when(jdbcTemplate.batchUpdate(anyString(), anyList())).thenReturn(new int[]{1, 1});

        CsvPriceLoader loader = new CsvPriceLoader(properties, jdbcTemplate);
        loader.run(new DefaultApplicationArguments(new String[]{}));

        verify(jdbcTemplate, times(1)).update("delete from price_points");
        verify(jdbcTemplate, times(1)).batchUpdate(anyString(), anyList());
        assertThat(Files.exists(csv)).isTrue();
    }
}
