package com.bglo.linktracker.dto;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import jakarta.servlet.http.HttpServletRequest;

public record RawClickContext(
    long slugId,
    String ip,
    String userAgent,
    String referer,
    String acceptLanguage,
    Map<String, String> uaHeaders
) {
    public RawClickContext {
        uaHeaders = uaHeaders == null
            ? Map.of()
            : Collections.unmodifiableMap(new LinkedHashMap<>(uaHeaders));
    }

    /**
     * Create a RawClickContext from a servlet request.
     * @param slugId The ID of the slug.
     * @param req The servlet request.
     * @return The RawClickContext.
     */
    public static RawClickContext from(long slugId, HttpServletRequest req) {
        Objects.requireNonNull(req, "req must not be null");
        return from(slugId, extractClientIp(req), req);
    }

    /**
     * Create a RawClickContext from a servlet request.
     * @param slugId The ID of the slug.
     * @param clientIp The client IP address.
     * @param req The servlet request.
     * @return The RawClickContext.
     */
    public static RawClickContext from(long slugId, String clientIp, HttpServletRequest req) {
        Objects.requireNonNull(req, "req must not be null");

        // Extract IP address from clientIp or servlet request
        String ip = trimToNull(clientIp);
        if (ip == null) {
            ip = extractClientIp(req);
        }

        // Map for User-Agent Client Hints and Web Bot Auth header
        Map<String, String> headers = new LinkedHashMap<>();
        String ua = trimToNull(req.getHeader("User-Agent"));
        if (ua != null) {
            headers.put("User-Agent", ua);
        }

        // Capture UA Client Hints and Web Bot Auth header for YAUAA
        Enumeration<String> names = req.getHeaderNames();
        while (names != null && names.hasMoreElements()) {
            String name = names.nextElement();
            if (isUaExtraHeader(name)) {
                String value = trimToNull(req.getHeader(name));
                if (value != null) {
                    headers.put(name, value);
                }
            }
        }

        return new RawClickContext(
            slugId,
            ip,
            ua,
            trimToNull(req.getHeader("Referer")),
            trimToNull(req.getHeader("Accept-Language")),
            headers
        );
    }

    /**
     * Check if a header name is a UA extra header.
     * @param name The header name.
     * @return True if the header is a UA extra header, false otherwise.
     */
    private static boolean isUaExtraHeader(String name) {
        return name != null
            && (name.regionMatches(true, 0, "sec-ch-ua", 0, 9)
                || name.equalsIgnoreCase("Signature-Agent"));
    }

    /**
     * Extract the client IP address from a servlet request.
     * @param req The servlet request.
     * @return The client IP address.
     */
    private static String extractClientIp(HttpServletRequest req) {
        String forwardedFor = trimToNull(req.getHeader("X-Forwarded-For"));
        if (forwardedFor != null) {
            int commaIdx = forwardedFor.indexOf(',');
            String firstHop = commaIdx >= 0 ? forwardedFor.substring(0, commaIdx) : forwardedFor;
            String parsed = trimToNull(firstHop);
            if (parsed != null) {
                return parsed;
            }
        }

        String realIp = trimToNull(req.getHeader("X-Real-IP"));
        if (realIp != null) {
            return realIp;
        }

        return trimToNull(req.getRemoteAddr());
    }

    /**
     * Trim a string to null if it is null or empty.
     * @param value The string to trim.
     * @return The trimmed string, or null if the string is null or empty.
     */
    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}