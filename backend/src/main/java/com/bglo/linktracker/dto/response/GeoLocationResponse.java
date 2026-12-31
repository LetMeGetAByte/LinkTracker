package com.bglo.linktracker.dto.response;

public record GeoLocationResponse(
    String query,
    String country,
    String region,
    String city,
    String zip,
    String timezone,
    String isp,
    String org,
    Boolean mobile,
    Boolean proxy,
    Boolean hosting
) {}