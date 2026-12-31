package com.bglo.linktracker.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class RawClickContextTests {

    @Test
    void fromExtractsFirstHopFromXForwardedForOverOtherIpHeaders() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", " 203.0.113.10 , 10.0.0.1, 172.16.0.5");
        request.addHeader("X-Real-IP", "198.51.100.2");
        request.setRemoteAddr("127.0.0.1");

        RawClickContext ctx = RawClickContext.from(42L, request);

        assertThat(ctx.slugId()).isEqualTo(42L);
        assertThat(ctx.ip()).isEqualTo("203.0.113.10");
    }

    @Test
    void fromFallsBackToXRealIpThenRemoteAddr() {
        MockHttpServletRequest realIpRequest = new MockHttpServletRequest();
        realIpRequest.addHeader("X-Forwarded-For", "   ");
        realIpRequest.addHeader("X-Real-IP", " 198.51.100.2 ");
        realIpRequest.setRemoteAddr("127.0.0.1");

        assertThat(RawClickContext.from(1L, realIpRequest).ip()).isEqualTo("198.51.100.2");

        MockHttpServletRequest remoteAddrRequest = new MockHttpServletRequest();
        remoteAddrRequest.setRemoteAddr("192.0.2.50");

        assertThat(RawClickContext.from(2L, remoteAddrRequest).ip()).isEqualTo("192.0.2.50");
    }

    @Test
    void fromWithExplicitClientIpOverridesRequestAndFallsBackWhenBlank() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "203.0.113.10");
        request.setRemoteAddr("127.0.0.1");

        RawClickContext explicit = RawClickContext.from(5L, " 198.51.100.55 ", request);
        assertThat(explicit.ip()).isEqualTo("198.51.100.55");

        RawClickContext blankFallback = RawClickContext.from(5L, "   ", request);
        assertThat(blankFallback.ip()).isEqualTo("203.0.113.10");

        RawClickContext nullFallback = RawClickContext.from(5L, null, request);
        assertThat(nullFallback.ip()).isEqualTo("203.0.113.10");
    }

    @Test
    void fromCapturesUaHeadersAndTrimsOptionalHeaders() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.7");
        request.addHeader("User-Agent", "  Mozilla/5.0 (X11; Linux x86_64)  ");
        request.addHeader("Sec-CH-UA", "\"Chromium\";v=\"131\"");
        request.addHeader("sec-ch-ua-platform", "\"Linux\"");
        request.addHeader("SEC-CH-UA-MOBILE", "?0");
        request.addHeader("Signature-Agent", "\"https://chatgpt.com\"");
        request.addHeader("Referer", "  https://example.org/post  ");
        request.addHeader("Accept-Language", "  en-US,en;q=0.9  ");
        request.addHeader("Authorization", "Bearer secret-token");
        request.addHeader("Cookie", "JSESSIONID=12345");
        request.addHeader("X-Custom-Header", "ignored");

        RawClickContext ctx = RawClickContext.from(9L, request);

        assertThat(ctx.userAgent()).isEqualTo("Mozilla/5.0 (X11; Linux x86_64)");
        assertThat(ctx.referer()).isEqualTo("https://example.org/post");
        assertThat(ctx.acceptLanguage()).isEqualTo("en-US,en;q=0.9");
        assertThat(ctx.uaHeaders())
            .containsEntry("User-Agent", "Mozilla/5.0 (X11; Linux x86_64)")
            .containsEntry("Sec-CH-UA", "\"Chromium\";v=\"131\"")
            .containsEntry("sec-ch-ua-platform", "\"Linux\"")
            .containsEntry("SEC-CH-UA-MOBILE", "?0")
            .containsEntry("Signature-Agent", "\"https://chatgpt.com\"")
            .doesNotContainKeys("Authorization", "Cookie", "X-Custom-Header", "Referer", "Accept-Language");
    }

    @Test
    void fromNormalizesBlankHeadersToNullAndOmitsBlankUaHeaders() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("   ");
        request.addHeader("User-Agent", "   ");
        request.addHeader("Sec-CH-UA", "   ");
        request.addHeader("Referer", "");
        request.addHeader("Accept-Language", "  ");

        RawClickContext ctx = RawClickContext.from(10L, request);

        assertThat(ctx.ip()).isNull();
        assertThat(ctx.userAgent()).isNull();
        assertThat(ctx.referer()).isNull();
        assertThat(ctx.acceptLanguage()).isNull();
        assertThat(ctx.uaHeaders()).isEmpty();
    }

    @Test
    void compactConstructorMakesUaHeadersDefensivelyUnmodifiable() {
        RawClickContext withNullMap = new RawClickContext(1L, null, null, null, null, null);
        assertThat(withNullMap.uaHeaders()).isEmpty();

        Map<String, String> mutable = new HashMap<>();
        mutable.put("User-Agent", "Mozilla/5.0");
        RawClickContext ctx = new RawClickContext(1L, null, "Mozilla/5.0", null, null, mutable);

        mutable.put("Sec-CH-UA", "mutated");
        assertThat(ctx.uaHeaders()).doesNotContainKey("Sec-CH-UA");
        assertThatThrownBy(() -> ctx.uaHeaders().put("Test", "Value"))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void fromRejectsNullRequest() {
        assertThatThrownBy(() -> RawClickContext.from(1L, null))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> RawClickContext.from(1L, "203.0.113.1", null))
            .isInstanceOf(NullPointerException.class);
    }
}
