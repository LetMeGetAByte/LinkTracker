package com.bglo.linktracker.service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Click;

import lombok.extern.slf4j.Slf4j;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;

@Service
@Slf4j
public class RequestTelemetryService {

    private static final Set<String> BOT_DEVICE_CLASSES = Set.of(
        "robot",
        "robot mobile",
        "robot imitator",
        "hacker"
    );

    private static final Set<String> BOT_AGENT_CLASSES = Set.of(
        "robot",
        "robot mobile",
        "robot imitator",
        "ai agent",
        "hacker",
        "testclient"
    );

    private final String hmacAlgorithm;
    private final UserAgentAnalyzer userAgentAnalyzer;
    private final SecretKeySpec hmacKey;

    public RequestTelemetryService(
        UserAgentAnalyzer userAgentAnalyzer,
        @Value("${app.visitor-hash-secret:}") String visitorHashSecret,
        @Value("${app.hmac-algorithm:HmacSHA256}") String hmacAlgorithm
    ) {
        this.userAgentAnalyzer = Objects.requireNonNull(userAgentAnalyzer, "userAgentAnalyzer must not be null");
        this.hmacAlgorithm = Objects.requireNonNull(hmacAlgorithm, "hmacAlgorithm must not be null");
        byte[] keyBytes;
        if (visitorHashSecret == null || visitorHashSecret.isBlank()) {
            keyBytes = new byte[32];
            new SecureRandom().nextBytes(keyBytes);
            log.warn("app.visitor-hash-secret is not configured; using an ephemeral HMAC key for visitor_hash");
        } else {
            keyBytes = visitorHashSecret.getBytes(StandardCharsets.UTF_8);
        }
        this.hmacKey = new SecretKeySpec(keyBytes, this.hmacAlgorithm);
    }

    /**
     * Populates request-derived telemetry fields on the provided Click entity from a RawClickContext.
     *
     * @param click The Click entity to populate.
     * @param ctx   The raw request context captured on the request thread.
     * @return The populated Click entity.
     */
    public Click populate(Click click, RawClickContext ctx) {
        Objects.requireNonNull(click, "click must not be null");
        Objects.requireNonNull(ctx, "ctx must not be null");

        if (click.getSlugId() == null) {
            click.setSlugId(ctx.slugId());
        }
        if (ctx.ip() != null) {
            click.setIp(ctx.ip());
        }

        click.setUserAgent(ctx.userAgent());
        click.setRefererUrl(ctx.referer());
        click.setRefererDomain(extractRefererDomain(ctx.referer()));

        String lang = extractPrimaryLanguage(ctx.acceptLanguage());
        click.setLang(lang);

        if (!ctx.uaHeaders().isEmpty()) {
            UserAgent parsed = userAgentAnalyzer.parse(ctx.uaHeaders());
            String deviceClass = cleanUaValue(parsed, UserAgent.DEVICE_CLASS);
            String agentClass = cleanUaValue(parsed, UserAgent.AGENT_CLASS);

            click.setBrowser(cleanUaValue(parsed, UserAgent.AGENT_NAME));
            click.setBrowserVersion(cleanUaValue(parsed, UserAgent.AGENT_VERSION));
            click.setOs(cleanUaValue(parsed, UserAgent.OPERATING_SYSTEM_NAME));
            click.setOsVersion(cleanUaValue(parsed, UserAgent.OPERATING_SYSTEM_VERSION));
            click.setDeviceClass(deviceClass);
            click.setBot(isBot(deviceClass, agentClass));
        }

        click.setVisitorHash(computeVisitorHash(click.getIp(), ctx.userAgent(), lang));
        return click;
    }

    private static String cleanUaValue(UserAgent ua, String fieldName) {
        if (ua.getConfidence(fieldName) < 0) {
            return null;
        }
        String value = ua.getValue(fieldName);
        if (value == null || value.isBlank()
            || UserAgent.UNKNOWN_VALUE.equals(value)
            || UserAgent.UNKNOWN_VERSION.equals(value)
            || UserAgent.UNKNOWN_NAME_VERSION.equals(value)
            || UserAgent.NULL_VALUE.equals(value)) {
            return null;
        }
        return value;
    }

    private static boolean isBot(String deviceClass, String agentClass) {
        return (deviceClass != null && BOT_DEVICE_CLASSES.contains(deviceClass.toLowerCase(Locale.ROOT)))
            || (agentClass != null && BOT_AGENT_CLASSES.contains(agentClass.toLowerCase(Locale.ROOT)));
    }

    private static String extractRefererDomain(String referer) {
        if (referer == null || referer.isBlank()) {
            return null;
        }
        try {
            URI uri = URI.create(referer.trim());
            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                return null;
            }
            String normalized = host.toLowerCase(Locale.ROOT);
            return normalized.endsWith(".") ? normalized.substring(0, normalized.length() - 1) : normalized;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String extractPrimaryLanguage(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.isBlank()) {
            return null;
        }
        try {
            List<Locale.LanguageRange> ranges = Locale.LanguageRange.parse(acceptLanguage);
            for (Locale.LanguageRange range : ranges) {
                String tag = range.getRange();
                if (!"*".equals(tag)) {
                    String normalized = Locale.forLanguageTag(tag).toLanguageTag();
                    if (!normalized.isBlank() && !"und".equals(normalized)) {
                        return normalized;
                    }
                }
            }
            return null;
        } catch (IllegalArgumentException e) {
            for (String part : acceptLanguage.split(",")) {
                String token = part.split(";", 2)[0].trim().replace('_', '-');
                if (!token.isEmpty() && !"*".equals(token)) {
                    String normalized = Locale.forLanguageTag(token).toLanguageTag();
                    if (!normalized.isBlank() && !"und".equals(normalized)) {
                        return normalized;
                    }
                }
            }
            return null;
        }
    }

    // HMAC hash of ip, useragent, and lang
    private byte[] computeVisitorHash(String ip, String userAgent, String lang) {
        if (ip == null && userAgent == null && lang == null) {
            return null;
        }
        try {
            Mac mac = Mac.getInstance(hmacAlgorithm);
            mac.init(hmacKey);
            String payload = (ip != null ? ip : "")
                + '\0' + (userAgent != null ? userAgent : "")
                + '\0' + (lang != null ? lang : "");
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to compute visitor HMAC", e);
        }
    }
}
