package com.murilodcosta.skriwo.interceptor;

import com.murilodcosta.skriwo.exception.RateLimitExceededException;
import com.murilodcosta.skriwo.service.RateLimitingService;
import com.murilodcosta.skriwo.service.RateLimitingService.OperationType;
import com.murilodcosta.skriwo.util.ClientIpResolver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitInterceptorTest {

    @Mock
    private ClientIpResolver clientIpResolver;

    @Mock
    private RateLimitingService rateLimitingService;

    @InjectMocks
    private RateLimitInterceptor rateLimitInterceptor;

    @Test
    @DisplayName("Should check WRITE rate limit for PUT /api/pads/{slug}")
    void shouldCheckWriteRateLimitForPutRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/pads/my-note");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(clientIpResolver.resolve(request)).thenReturn("189.10.20.30");

        boolean allowed = rateLimitInterceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        verify(rateLimitingService).checkRateLimit("189.10.20.30", OperationType.WRITE);
    }

    @Test
    @DisplayName("Should check READ rate limit for GET /api/pads/{slug}")
    void shouldCheckReadRateLimitForGetRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/pads/my-note");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(clientIpResolver.resolve(request)).thenReturn("189.10.20.30");

        boolean allowed = rateLimitInterceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        verify(rateLimitingService).checkRateLimit("189.10.20.30", OperationType.READ);
    }

    @Test
    @DisplayName("Should check STREAM rate limit for GET /api/pads/{slug}/stream")
    void shouldCheckStreamRateLimitForSseRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/pads/my-note/stream");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(clientIpResolver.resolve(request)).thenReturn("189.10.20.30");

        boolean allowed = rateLimitInterceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        verify(rateLimitingService).checkRateLimit("189.10.20.30", OperationType.STREAM);
    }

    @Test
    @DisplayName("Should ignore OPTIONS requests without consuming rate limit tokens")
    void shouldIgnoreOptionsRequests() {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/pads/my-note");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = rateLimitInterceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        verifyNoInteractions(clientIpResolver, rateLimitingService);
    }

    @Test
    @DisplayName("Should propagate RateLimitExceededException when rate limit is exceeded")
    void shouldPropagateRateLimitExceededException() {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/pads/my-note");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(clientIpResolver.resolve(request)).thenReturn("189.10.20.30");
        doThrow(new RateLimitExceededException(10L))
                .when(rateLimitingService).checkRateLimit("189.10.20.30", OperationType.WRITE);

        assertThatThrownBy(() -> rateLimitInterceptor.preHandle(request, response, new Object()))
                .isInstanceOf(RateLimitExceededException.class);
    }
}
