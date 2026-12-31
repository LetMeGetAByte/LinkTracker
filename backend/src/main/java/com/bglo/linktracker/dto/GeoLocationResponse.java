package com.bglo.linktracker.dto;

public record GeoLocationResponse(
    String query,
    String status,
    String country,
    String countryCode,
    String region,
    String regionName,
    String city,
    String zip,
    double lat,
    double lon,
    String timezone,
    String isp,
    String org,
    String as
) {}