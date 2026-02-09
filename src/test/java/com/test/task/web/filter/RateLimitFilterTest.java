package com.test.task.web.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.task.config.AppProperties;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;

/**
 * Unit tests for rate limiting filter.
 */
class RateLimitFilterTest {

    /**
     * Verifies rate limit returns HTTP 429 when exceeded.
     */
    @Test
    void blocksRequestsWhenLimitExceeded() throws Exception {
        AppProperties properties = new AppProperties();
        properties.getRateLimit().setCapacity(1);
        properties.getRateLimit().setRefillTokens(1);

        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        RateLimitFilter filter = new RateLimitFilter(properties, objectMapper);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        filter.doFilter(request, secondResponse, chain);

        assertThat(secondResponse.getStatus()).isEqualTo(429);
        assertThat(secondResponse.getContentAsString()).contains("RATE_LIMIT_EXCEEDED");
    }
}
