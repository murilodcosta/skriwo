package com.murilodcosta.skriwo.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * Resolves the real client IP address from an incoming HTTP request,
 * prioritizing Cloudflare and reverse proxy headers before falling back to remoteAddr.
 */
@Component
public class ClientIpResolver {

    private static final String CF_CONNECTING_IP_HEADER = "CF-Connecting-IP";
    private static final String X_FORWARDED_FOR_HEADER = "X-Forwarded-For";
    private static final String UNKNOWN_IP = "unknown";

    public String resolve(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN_IP;
        }

        String cfConnectingIp = request.getHeader(CF_CONNECTING_IP_HEADER);
        if (hasText(cfConnectingIp)) {
            return cfConnectingIp.trim();
        }

        String xForwardedFor = request.getHeader(X_FORWARDED_FOR_HEADER);
        if (hasText(xForwardedFor)) {
            String firstIp = xForwardedFor.split(",")[0].trim();
            if (!firstIp.isEmpty()) {
                return firstIp;
            }
        }

        String remoteAddr = request.getRemoteAddr();
        return hasText(remoteAddr) ? remoteAddr.trim() : UNKNOWN_IP;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank() && !UNKNOWN_IP.equalsIgnoreCase(value.trim());
    }
}
