package com.test.task.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI documentation configuration.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configures base OpenAPI metadata.
     *
     * @return OpenAPI model
     */
    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Crypto Recommendation Service")
                        .description("API for crypto normalization and recommendations")
                        .version("1.0.0")
                        .contact(new Contact().name("XM Candidate"))
                );
    }
}
