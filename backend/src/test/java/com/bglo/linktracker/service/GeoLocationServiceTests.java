package com.bglo.linktracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.entity.Click;

class GeoLocationServiceTests {

    private static final String BASE_URL = "http://ip-api.com/json";

    private MockRestServiceServer mockServer;
    private GeoLocationService geoLocationService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        this.mockServer = MockRestServiceServer.bindTo(builder).build();
        this.geoLocationService = new GeoLocationService(builder, BASE_URL);
    }

    @Test
    void populateMapsAllGeoLocationFieldsFromApiResponse() {
        String json = """
            {
                "query": "24.48.0.1",
                "country": "Canada",
                "region": "QC",
                "city": "Montreal",
                "zip": "H1K",
                "timezone": "America/Toronto",
                "isp": "Le Groupe Videotron Ltee",
                "org": "Videotron Ltee",
                "mobile": false,
                "proxy": true,
                "hosting": false
            }
            """;

        mockServer.expect(requestTo(BASE_URL + "/24.48.0.1/?fields=16983865"))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        Click click = new Click(1L);
        RawClickContext ctx = new RawClickContext(1L, "24.48.0.1", null, null, null, Map.of());

        Click result = geoLocationService.populate(click, ctx);

        mockServer.verify();
        assertThat(result).isSameAs(click);
        assertThat(result.getCountry()).isEqualTo("Canada");
        assertThat(result.getRegion()).isEqualTo("QC");
        assertThat(result.getCity()).isEqualTo("Montreal");
        assertThat(result.getZip()).isEqualTo("H1K");
        assertThat(result.getIpTimezone()).isEqualTo("America/Toronto");
        assertThat(result.getIsp()).isEqualTo("Le Groupe Videotron Ltee");
        assertThat(result.getOrg()).isEqualTo("Videotron Ltee");
        assertThat(result.getMobile()).isFalse();
        assertThat(result.getProxy()).isTrue();
        assertThat(result.getHosting()).isFalse();
    }

    @Test
    void populateHandlesPartialOrNullFieldsInApiResponse() {
        mockServer.expect(requestTo(BASE_URL + "/127.0.0.1/?fields=16983865"))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess("{\"query\":\"127.0.0.1\"}", MediaType.APPLICATION_JSON));

        Click click = new Click(2L);
        RawClickContext ctx = new RawClickContext(2L, "127.0.0.1", null, null, null, Map.of());

        Click result = geoLocationService.populate(click, ctx);

        mockServer.verify();
        assertThat(result.getCountry()).isNull();
        assertThat(result.getRegion()).isNull();
        assertThat(result.getCity()).isNull();
        assertThat(result.getZip()).isNull();
        assertThat(result.getIpTimezone()).isNull();
        assertThat(result.getIsp()).isNull();
        assertThat(result.getOrg()).isNull();
        assertThat(result.getMobile()).isNull();
        assertThat(result.getProxy()).isNull();
        assertThat(result.getHosting()).isNull();
    }

    @Test
    void populateSupportsIpv6Addresses() {
        String ipv6 = "2001:4860:4860::8888";
        String json = """
            {
                "query": "2001:4860:4860::8888",
                "country": "United States",
                "region": "CA",
                "city": "Mountain View",
                "zip": "94043",
                "timezone": "America/Los_Angeles",
                "isp": "Google LLC",
                "org": "Google Public DNS",
                "mobile": false,
                "proxy": false,
                "hosting": true
            }
            """;

        mockServer.expect(requestTo(BASE_URL + "/2001%3A4860%3A4860%3A%3A8888/?fields=16983865"))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        Click click = new Click(3L);
        RawClickContext ctx = new RawClickContext(3L, ipv6, null, null, null, Map.of());

        Click result = geoLocationService.populate(click, ctx);

        mockServer.verify();
        assertThat(result.getCountry()).isEqualTo("United States");
        assertThat(result.getCity()).isEqualTo("Mountain View");
        assertThat(result.getHosting()).isTrue();
    }

    @Test
    void populateSkipsApiCallWhenIpIsNullOrBlank() {
        Click clickWithNullIp = new Click(4L);
        RawClickContext nullIpCtx = new RawClickContext(4L, null, null, null, null, Map.of());
        assertThat(geoLocationService.populate(clickWithNullIp, nullIpCtx)).isSameAs(clickWithNullIp);

        Click clickWithBlankIp = new Click(4L);
        RawClickContext blankIpCtx = new RawClickContext(4L, "   ", null, null, null, Map.of());
        assertThat(geoLocationService.populate(clickWithBlankIp, blankIpCtx)).isSameAs(clickWithBlankIp);

        mockServer.verify();
        assertThat(clickWithNullIp.getCountry()).isNull();
        assertThat(clickWithBlankIp.getCountry()).isNull();
    }

    @Test
    void populateReturnsClickUnchangedWhenApiReturnsEmptyBody() {
        mockServer.expect(requestTo(BASE_URL + "/203.0.113.5/?fields=16983865"))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess());

        Click click = new Click(5L);
        RawClickContext ctx = new RawClickContext(5L, "203.0.113.5", null, null, null, Map.of());

        Click result = geoLocationService.populate(click, ctx);

        mockServer.verify();
        assertThat(result).isSameAs(click);
        assertThat(result.getCountry()).isNull();
    }

    @Test
    void populatePropagatesUpstreamHttpErrors() {
        mockServer.expect(requestTo(BASE_URL + "/198.51.100.7/?fields=16983865"))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        Click click = new Click(6L);
        RawClickContext ctx = new RawClickContext(6L, "198.51.100.7", null, null, null, Map.of());

        assertThatThrownBy(() -> geoLocationService.populate(click, ctx))
            .isInstanceOf(RestClientResponseException.class);
        mockServer.verify();
    }

    @Test
    void populateRejectsNullArguments() {
        Click click = new Click(7L);
        RawClickContext ctx = new RawClickContext(7L, "203.0.113.1", null, null, null, Map.of());

        assertThatThrownBy(() -> geoLocationService.populate(null, ctx))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> geoLocationService.populate(click, null))
            .isInstanceOf(NullPointerException.class);
    }
}
