package com.murilodcosta.skriwo.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class ProductionProfileConfigTest {

    @Test
    @DisplayName("application-prod.properties should disable SQL logs, OpenAPI docs, and require env vars without default secrets")
    void shouldEnforceProductionSecuritySettings() throws IOException {
        ClassPathResource resource = new ClassPathResource("application-prod.properties");
        assertThat(resource.exists()).isTrue();

        Properties props = new Properties();
        try (var inputStream = resource.getInputStream()) {
            props.load(inputStream);
        }

        // Database credentials must come strictly from environment variables with NO fallback values
        assertThat(props.getProperty("spring.datasource.url")).isEqualTo("${DB_URL}");
        assertThat(props.getProperty("spring.datasource.username")).isEqualTo("${DB_USERNAME}");
        assertThat(props.getProperty("spring.datasource.password")).isEqualTo("${DB_PASSWORD}");

        // JPA hardening
        assertThat(props.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
        assertThat(props.getProperty("spring.jpa.generate-ddl")).isEqualTo("false");
        assertThat(props.getProperty("spring.jpa.show-sql")).isEqualTo("false");
        assertThat(props.getProperty("spring.jpa.open-in-view")).isEqualTo("false");

        // OpenAPI / Swagger must be disabled in production
        assertThat(props.getProperty("springdoc.api-docs.enabled")).isEqualTo("false");
        assertThat(props.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("false");

        // Graceful shutdown & safe error responses
        assertThat(props.getProperty("server.shutdown")).isEqualTo("graceful");
        assertThat(props.getProperty("server.error.include-stacktrace")).isEqualTo("never");
        assertThat(props.getProperty("server.error.include-message")).isEqualTo("never");
    }
}
