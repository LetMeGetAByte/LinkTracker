package com.bglo.linktracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.bglo.linktracker.config.TelemetryConfig;
import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Click;

import nl.basjes.parse.useragent.UserAgentAnalyzer;

class RequestTelemetryServiceTests {

    private static final String TEST_SECRET = "unit-test-visitor-hash-secret";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private static UserAgentAnalyzer analyzer;

    @BeforeAll
    static void initAnalyzer() {
        analyzer = new TelemetryConfig().userAgentAnalyzer();
    }

    private RequestTelemetryService createService(String secret) {
        return new RequestTelemetryService(analyzer, secret, HMAC_ALGORITHM);
    }

    private static byte[] expectedHmac(String secret, String ip, String userAgent, String lang) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
        String payload = (ip != null ? ip : "")
            + '\0' + (userAgent != null ? userAgent : "")
            + '\0' + (lang != null ? lang : "");
        return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void populateExtractsBrowserOsRefererLanguageAndVisitorHashForDesktopRequest() throws Exception {
        RequestTelemetryService service = createService(TEST_SECRET);
        String firefoxUa = "Mozilla/5.0 (X11; Ubuntu; Linux x86_64; rv:133.0) Gecko/20100101 Firefox/133.0";

        RawClickContext ctx = new RawClickContext(
            15L,
            "203.0.113.10",
            firefoxUa,
            "https://News.YCombinator.com./item?id=42",
            "fr-CH, fr;q=0.9, en;q=0.8, *;q=0.5",
            Map.of("User-Agent", firefoxUa)
        );
        Click click = new Click(15L);

        Click result = service.populate(click, ctx);

        assertThat(result).isSameAs(click);
        assertThat(result.getSlugId()).isEqualTo(15L);
        assertThat(result.getIp()).isEqualTo("203.0.113.10");
        assertThat(result.getUserAgent()).isEqualTo(firefoxUa);
        assertThat(result.getRefererUrl()).isEqualTo("https://News.YCombinator.com./item?id=42");
        assertThat(result.getRefererDomain()).isEqualTo("news.ycombinator.com");
        assertThat(result.getLang()).isEqualTo("fr-CH");
        assertThat(result.getBrowser()).isEqualTo("Firefox");
        assertThat(result.getBrowserVersion()).isEqualTo("133.0");
        assertThat(result.getOs()).isEqualTo("Ubuntu");
        assertThat(result.getDeviceClass()).isEqualTo("Desktop");
        assertThat(result.isBot()).isFalse();
        assertThat(result.getVisitorHash())
            .isEqualTo(expectedHmac(TEST_SECRET, "203.0.113.10", firefoxUa, "fr-CH"));
    }

    @Test
    void populateDetectsPhoneBrowserAndMarksNonBot() {
        RequestTelemetryService service = createService(TEST_SECRET);
        String iphoneUa = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_6 like Mac OS X) "
            + "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.6 Mobile/15E148 Safari/604.1";

        RawClickContext ctx = new RawClickContext(
            20L,
            "198.51.100.12",
            iphoneUa,
            null,
            "en-US",
            Map.of("User-Agent", iphoneUa)
        );

        Click result = service.populate(new Click(20L), ctx);

        assertThat(result.getBrowser()).isEqualTo("Safari");
        assertThat(result.getOs()).isEqualTo("iOS");
        assertThat(result.getDeviceClass()).isEqualTo("Phone");
        assertThat(result.isBot()).isFalse();
    }

    @Test
    void populateDetectsBotsFromCrawlerAndAutomatedClientUserAgents() {
        RequestTelemetryService service = createService(TEST_SECRET);
        String googlebotUa = "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)";
        String curlUa = "curl/8.7.1";

        Click googlebotClick = service.populate(
            new Click(21L),
            new RawClickContext(21L, "66.249.66.1", googlebotUa, null, null, Map.of("User-Agent", googlebotUa))
        );
        assertThat(googlebotClick.isBot()).isTrue();
        assertThat(googlebotClick.getBrowser()).isEqualTo("Googlebot");

        Click curlClick = service.populate(
            new Click(22L),
            new RawClickContext(22L, "198.51.100.99", curlUa, null, null, Map.of("User-Agent", curlUa))
        );
        assertThat(curlClick.isBot()).isTrue();
        assertThat(curlClick.getBrowser()).isEqualTo("Curl");
    }

    @Test
    void populateUsesClientHintsWhenPresentInUaHeaders() {
        RequestTelemetryService service = createService(TEST_SECRET);
        String reducedUa = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

        Map<String, String> headers = Map.of(
            "User-Agent", reducedUa,
            "Sec-CH-UA", "\"Google Chrome\";v=\"131\", \"Chromium\";v=\"131\", \"Not_A Brand\";v=\"24\"",
            "Sec-CH-UA-Mobile", "?0",
            "Sec-CH-UA-Platform", "\"Windows\"",
            "Sec-CH-UA-Platform-Version", "\"15.0.0\""
        );

        RawClickContext ctx = new RawClickContext(23L, "203.0.113.20", reducedUa, null, "en-US", headers);
        Click result = service.populate(new Click(23L), ctx);

        assertThat(result.getBrowser()).isEqualTo("Chrome");
        assertThat(result.getOs()).isEqualTo("Windows NT");
        assertThat(result.getDeviceClass()).isEqualTo("Desktop");
        assertThat(result.isBot()).isFalse();
    }

    @Test
    void populateRespectsAcceptLanguageQualityWeightsWildcardsAndFallbackParsing() {
        RequestTelemetryService service = createService(TEST_SECRET);

        Click weighted = service.populate(
            new Click(30L),
            new RawClickContext(30L, "203.0.113.1", null, null, "*;q=0.1, en-GB;q=0.8, de-DE;q=0.9", Map.of())
        );
        assertThat(weighted.getLang()).isEqualTo("de-DE");

        Click wildcardOnly = service.populate(
            new Click(30L),
            new RawClickContext(30L, "203.0.113.1", null, null, "*", Map.of())
        );
        assertThat(wildcardOnly.getLang()).isNull();

        Click malformedFallback = service.populate(
            new Click(30L),
            new RawClickContext(30L, "203.0.113.1", null, null, "en_US;q=notanumber, fr", Map.of())
        );
        assertThat(malformedFallback.getLang()).isEqualTo("en-US");

        Click blankLang = service.populate(
            new Click(30L),
            new RawClickContext(30L, "203.0.113.1", null, null, "   ", Map.of())
        );
        assertThat(blankLang.getLang()).isNull();
    }

    @Test
    void populateHandlesMalformedAndRelativeReferersGracefully() {
        RequestTelemetryService service = createService(TEST_SECRET);

        Click invalidUri = service.populate(
            new Click(31L),
            new RawClickContext(31L, "203.0.113.1", null, "not a valid :// uri", null, Map.of())
        );
        assertThat(invalidUri.getRefererUrl()).isEqualTo("not a valid :// uri");
        assertThat(invalidUri.getRefererDomain()).isNull();

        Click relativeUri = service.populate(
            new Click(31L),
            new RawClickContext(31L, "203.0.113.1", null, "/relative/path", null, Map.of())
        );
        assertThat(relativeUri.getRefererUrl()).isEqualTo("/relative/path");
        assertThat(relativeUri.getRefererDomain()).isNull();

        Click blankReferer = service.populate(
            new Click(31L),
            new RawClickContext(31L, "203.0.113.1", null, "   ", null, Map.of())
        );
        assertThat(blankReferer.getRefererDomain()).isNull();
    }

    @Test
    void populatePreservesExistingSlugIdAndSetsSlugIdWhenMissing() {
        RequestTelemetryService service = createService(TEST_SECRET);
        RawClickContext ctx = new RawClickContext(99L, null, null, null, "en-US", Map.of());

        Click existingSlugClick = new Click(42L).setIp("203.0.113.50");
        service.populate(existingSlugClick, ctx);
        assertThat(existingSlugClick.getSlugId()).isEqualTo(42L);
        assertThat(existingSlugClick.getIp()).isEqualTo("203.0.113.50");
        assertThat(existingSlugClick.getVisitorHash()).isNotNull();

        Click emptyClick = new Click();
        service.populate(emptyClick, ctx);
        assertThat(emptyClick.getSlugId()).isEqualTo(99L);
    }

    @Test
    void populateSkipsUaParsingWhenHeadersEmptyAndProducesNullHashWhenIdentityFieldsAbsent() {
        RequestTelemetryService service = createService(TEST_SECRET);
        RawClickContext emptyCtx = new RawClickContext(50L, null, null, null, null, Map.of());

        Click result = service.populate(new Click(50L), emptyCtx);

        assertThat(result.getBrowser()).isNull();
        assertThat(result.getBrowserVersion()).isNull();
        assertThat(result.getOs()).isNull();
        assertThat(result.getOsVersion()).isNull();
        assertThat(result.getDeviceClass()).isNull();
        assertThat(result.isBot()).isFalse();
        assertThat(result.getVisitorHash()).isNull();
    }

    @Test
    void visitorHashIsDeterministicPerSecretAndSupportsEphemeralFallbackSecret() {
        RequestTelemetryService serviceA = createService("shared-secret");
        RequestTelemetryService serviceB = createService("shared-secret");
        RequestTelemetryService differentSecret = createService("other-secret");
        RequestTelemetryService ephemeralA = createService("");
        RequestTelemetryService ephemeralB = createService("   ");

        RawClickContext ctx = new RawClickContext(60L, "203.0.113.10", "Mozilla/5.0", null, "en-US", Map.of());
        RawClickContext differentIpCtx = new RawClickContext(60L, "203.0.113.11", "Mozilla/5.0", null, "en-US", Map.of());

        byte[] hashA = serviceA.populate(new Click(60L), ctx).getVisitorHash();
        byte[] hashB = serviceB.populate(new Click(60L), ctx).getVisitorHash();
        byte[] hashOtherSecret = differentSecret.populate(new Click(60L), ctx).getVisitorHash();
        byte[] hashDifferentIp = serviceA.populate(new Click(60L), differentIpCtx).getVisitorHash();
        byte[] hashEphemeralA = ephemeralA.populate(new Click(60L), ctx).getVisitorHash();
        byte[] hashEphemeralB = ephemeralB.populate(new Click(60L), ctx).getVisitorHash();

        assertThat(hashA).hasSize(32).isEqualTo(hashB);
        assertThat(hashA).isNotEqualTo(hashOtherSecret);
        assertThat(hashA).isNotEqualTo(hashDifferentIp);
        assertThat(hashEphemeralA).hasSize(32).isNotEqualTo(hashEphemeralB);
    }

    @Test
    void constructorAndPopulateRejectNullArguments() {
        assertThatThrownBy(() -> new RequestTelemetryService(null, TEST_SECRET, HMAC_ALGORITHM))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new RequestTelemetryService(analyzer, TEST_SECRET, null))
            .isInstanceOf(NullPointerException.class);

        RequestTelemetryService service = createService(TEST_SECRET);
        Click click = new Click(1L);
        RawClickContext ctx = new RawClickContext(1L, "203.0.113.1", null, null, null, Map.of());

        assertThatThrownBy(() -> service.populate(null, ctx))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.populate(click, null))
            .isInstanceOf(NullPointerException.class);
    }
}
