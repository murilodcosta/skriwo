package com.murilodcosta.skriwo.service;

import com.murilodcosta.skriwo.exception.RateLimitExceededException;
import com.murilodcosta.skriwo.service.RateLimitingService.OperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RateLimitingServiceTest {

    private RateLimitingService rateLimitingService;

    @BeforeEach
    void setUp() {
        rateLimitingService = new RateLimitingService();
    }

    @Test
    @DisplayName("Should allow WRITE requests up to capacity (60/min) and reject the 61st with RateLimitExceededException")
    void shouldEnforceWriteRateLimit() {
        String clientIp = "198.51.100.10";

        for (int i = 0; i < OperationType.WRITE.getCapacityPerMinute(); i++) {
            assertThatCode(() -> rateLimitingService.checkRateLimit(clientIp, OperationType.WRITE))
                    .doesNotThrowAnyException();
        }

        assertThatThrownBy(() -> rateLimitingService.checkRateLimit(clientIp, OperationType.WRITE))
                .isInstanceOf(RateLimitExceededException.class)
                .satisfies(ex -> {
                    RateLimitExceededException rateLimitEx = (RateLimitExceededException) ex;
                    assertThat(rateLimitEx.getRetryAfterSeconds()).isGreaterThanOrEqualTo(1L);
                });
    }

    @Test
    @DisplayName("Should allow STREAM requests up to capacity (30/min) and reject the 31st")
    void shouldEnforceStreamRateLimit() {
        String clientIp = "198.51.100.20";

        for (int i = 0; i < OperationType.STREAM.getCapacityPerMinute(); i++) {
            assertThatCode(() -> rateLimitingService.checkRateLimit(clientIp, OperationType.STREAM))
                    .doesNotThrowAnyException();
        }

        assertThatThrownBy(() -> rateLimitingService.checkRateLimit(clientIp, OperationType.STREAM))
                .isInstanceOf(RateLimitExceededException.class);
    }

    @Test
    @DisplayName("Should isolate rate limit buckets by IP address and by OperationType")
    void shouldIsolateBucketsByIpAndOperationType() {
        String ipA = "203.0.113.1";
        String ipB = "203.0.113.2";

        // Exhaust STREAM bucket for ipA
        for (int i = 0; i < OperationType.STREAM.getCapacityPerMinute(); i++) {
            rateLimitingService.checkRateLimit(ipA, OperationType.STREAM);
        }

        assertThatThrownBy(() -> rateLimitingService.checkRateLimit(ipA, OperationType.STREAM))
                .isInstanceOf(RateLimitExceededException.class);

        // READ and WRITE for ipA should still be allowed
        assertThatCode(() -> rateLimitingService.checkRateLimit(ipA, OperationType.READ))
                .doesNotThrowAnyException();
        assertThatCode(() -> rateLimitingService.checkRateLimit(ipA, OperationType.WRITE))
                .doesNotThrowAnyException();

        // STREAM for ipB should still be allowed
        assertThatCode(() -> rateLimitingService.checkRateLimit(ipB, OperationType.STREAM))
                .doesNotThrowAnyException();
    }
}
