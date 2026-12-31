package com.bglo.linktracker.service;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.bglo.linktracker.dto.RawClickContext;
import com.bglo.linktracker.dto.response.GeoLocationResponse;
import com.bglo.linktracker.entity.Click;

@Service
public class GeoLocationService {

    private final RestClient restClient;

    public GeoLocationService(
        RestClient.Builder builder,
        @Value("${app.geoloc-api-url}") String geolocApiUrl
    ) {
        this.restClient = builder.baseUrl(geolocApiUrl).build();
    }

    /**
     * Makes a request to ip-api.com to get the geo location of the user.
     * Then updates the click object with the geo location data.
     * @param click The click object to update.
     * @param rawClickContext The raw click context to get the user's IP address.
     * @return The updated click object.
     */
    public Click populate(Click click, RawClickContext rawClickContext) {
        Objects.requireNonNull(click, "click must not be null");
        Objects.requireNonNull(rawClickContext, "rawClickContext must not be null");

        if (rawClickContext.ip() == null || rawClickContext.ip().isBlank()) {
            return click;
        }

        // 16983865 is the numeric for fields listed in GeoLocationResponse class
        GeoLocationResponse response =
            restClient
                .get()
                .uri("/{ip}/?fields=16983865", rawClickContext.ip())
                .retrieve()
                .body(GeoLocationResponse.class);

        if (response == null) {
            return click;
        }

        return click
                .setCountry(response.country())
                .setRegion(response.region())
                .setCity(response.city())
                .setZip(response.zip())
                .setIpTimezone(response.timezone())
                .setIsp(response.isp())
                .setOrg(response.org())
                .setMobile(response.mobile())
                .setProxy(response.proxy())
                .setHosting(response.hosting());
    }

    // TODO: Impl async version
    // public void populateAsync(Click click, HttpServletRequest request) {
        
    // }
}
