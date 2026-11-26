package com.murilodcosta.skriwo.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class ClientIpResolverTest {

    private ClientIpResolver clientIpResolver;

    @BeforeEach
    void setUp() {
        clientIpResolver = new ClientIpResolver();
    }

    @Test
    @DisplayName("Should prioritize CF-Connecting-IP header when present")
    void shouldPrioritizeCfConnectingIpHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("CF-Connecting-IP", "  189.10.20.30  ");
        request.addHeader("X-Forwarded-For", "203.0.113.195, 172.64.0.10");
        request.setRemoteAddr("172.18.0.2");

        String resolvedIp = clientIpResolver.resolve(request);

        assertThat(resolvedIp).isEqualTo("189.10.20.30");
    }

    @Test
    @DisplayName("Should extract first IP from X-Forwarded-For when CF-Connecting-IP is absent")
    void shouldExtractFirstIpFromXForwardedFor() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", " 203.0.113.195 , 172.64.0.10, 172.18.0.2 ");
        request.setRemoteAddr("172.18.0.2");

        String resolvedIp = clientIpResolver.resolve(request);

        assertThat(resolvedIp).isEqualTo("203.0.113.195");
    }

    @Test
    @DisplayName("Should fall back to X-Forwarded-For when CF-Connecting-IP is blank or unknown")
    void shouldFallbackToXForwardedForWhenCfConnectingIpIsBlank() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("CF-Connecting-IP", "   ");
        request.addHeader("X-Forwarded-For", "198.51.100.42");
        request.setRemoteAddr("127.0.0.1");

        String resolvedIp = clientIpResolver.resolve(request);

        assertThat(resolvedIp).isEqualTo("198.51.100.42");
    }

    @Test
    @DisplayName("Should fall back to remoteAddr when proxy headers are absent or blank")
    void shouldFallbackToRemoteAddrWhenHeadersAreAbsent() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "   ");
        request.setRemoteAddr("127.0.0.1");

        String resolvedIp = clientIpResolver.resolve(request);

        assertThat(resolvedIp).isEqualTo("127.0.0.1");
    }

    @Test
    @DisplayName("Should return 'unknown' when request is null or remoteAddr is blank")
    void shouldReturnUnknownWhenRequestIsNullOrEmpty() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("");

        assertThat(clientIpResolver.resolve(null)).isEqualTo("unknown");
        assertThat(clientIpResolver.resolve(request)).isEqualTo("unknown");
    }
}
