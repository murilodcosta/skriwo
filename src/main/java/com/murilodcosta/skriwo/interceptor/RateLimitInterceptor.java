package com.murilodcosta.skriwo.interceptor;

import com.murilodcosta.skriwo.service.RateLimitingService;
import com.murilodcosta.skriwo.service.RateLimitingService.OperationType;
import com.murilodcosta.skriwo.util.ClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Web MVC interceptor that enforces per-IP rate limits on /api/pads/** endpoints.
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final ClientIpResolver clientIpResolver;
    private final RateLimitingService rateLimitingService;

    public RateLimitInterceptor(ClientIpResolver clientIpResolver, RateLimitingService rateLimitingService) {
        this.clientIpResolver = clientIpResolver;
        this.rateLimitingService = rateLimitingService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        OperationType operationType = resolveOperationType(method, uri);
        if (operationType != null) {
            String clientIp = clientIpResolver.resolve(request);
            rateLimitingService.checkRateLimit(clientIp, operationType);
        }

        return true;
    }

    private OperationType resolveOperationType(String method, String uri) {
        if ("PUT".equalsIgnoreCase(method)) {
            return OperationType.WRITE;
        }
        if ("GET".equalsIgnoreCase(method)) {
            if (uri != null && uri.endsWith("/stream")) {
                return OperationType.STREAM;
            }
            return OperationType.READ;
        }
        return null;
    }
}
