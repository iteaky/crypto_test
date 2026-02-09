package com.test.task.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Integration tests for IP rate limiting.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RateLimitIntegrationTest {

    /**
     * Registers Testcontainers and rate-limit properties for Spring Boot.
     *
     * @param registry property registry
     */
    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("app.rate-limit.capacity", () -> "1");
        registry.add("app.rate-limit.refill-tokens", () -> "1");
        registry.add("app.rate-limit.refill-duration", () -> "PT1H");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    /**
     * Verifies requests are blocked after the rate limit is exceeded.
     */
    @Test
    void rateLimitBlocksAfterThreshold() {
        String url = "http://localhost:" + port + "/api/cryptos/supported";
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Forwarded-For", "10.10.10.10");
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> first = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        ResponseEntity<String> second = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        assertThat(first.getStatusCode().value()).isEqualTo(200);
        assertThat(second.getStatusCode().value()).isEqualTo(429);
        assertThat(second.getBody()).contains("RATE_LIMIT_EXCEEDED");
    }
}
