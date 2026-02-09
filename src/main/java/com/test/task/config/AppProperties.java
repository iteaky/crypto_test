package com.test.task.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application-specific configuration properties.
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Data data = new Data();
    private final RateLimit rateLimit = new RateLimit();

    /**
     * Returns CSV ingestion settings.
     *
     * @return data properties
     */
    public Data getData() {
        return data;
    }

    /**
     * Returns rate limit settings.
     *
     * @return rate limit properties
     */
    public RateLimit getRateLimit() {
        return rateLimit;
    }

    /**
     * CSV ingestion configuration.
     */
    public static class Data {
        private String pricesPath = "prices";
        private boolean reloadOnStartup = true;
        private int batchSize = 500;

        /**
         * Returns the CSV folder path.
         *
         * @return prices folder
         */
        public String getPricesPath() {
            return pricesPath;
        }

        /**
         * Sets the CSV folder path.
         *
         * @param pricesPath folder path
         */
        public void setPricesPath(String pricesPath) {
            this.pricesPath = pricesPath;
        }

        /**
         * Indicates whether data should be reloaded on startup.
         *
         * @return true if reload enabled
         */
        public boolean isReloadOnStartup() {
            return reloadOnStartup;
        }

        /**
         * Sets reload-on-startup flag.
         *
         * @param reloadOnStartup reload flag
         */
        public void setReloadOnStartup(boolean reloadOnStartup) {
            this.reloadOnStartup = reloadOnStartup;
        }

        /**
         * Returns the batch size for JDBC inserts.
         *
         * @return batch size
         */
        public int getBatchSize() {
            return batchSize;
        }

        /**
         * Sets the batch size for JDBC inserts.
         *
         * @param batchSize batch size
         */
        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }
    }

    /**
     * Rate-limiting configuration.
     */
    public static class RateLimit {
        private long capacity = 100;
        private long refillTokens = 100;
        private Duration refillDuration = Duration.ofMinutes(1);

        /**
         * Returns bucket capacity.
         *
         * @return capacity
         */
        public long getCapacity() {
            return capacity;
        }

        /**
         * Sets bucket capacity.
         *
         * @param capacity capacity
         */
        public void setCapacity(long capacity) {
            this.capacity = capacity;
        }

        /**
         * Returns refill token count.
         *
         * @return tokens per refill
         */
        public long getRefillTokens() {
            return refillTokens;
        }

        /**
         * Sets refill token count.
         *
         * @param refillTokens tokens per refill
         */
        public void setRefillTokens(long refillTokens) {
            this.refillTokens = refillTokens;
        }

        /**
         * Returns refill duration.
         *
         * @return refill duration
         */
        public Duration getRefillDuration() {
            return refillDuration;
        }

        /**
         * Sets refill duration.
         *
         * @param refillDuration duration
         */
        public void setRefillDuration(Duration refillDuration) {
            this.refillDuration = refillDuration;
        }
    }
}
