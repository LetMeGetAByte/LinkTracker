package com.bglo.linktracker.entity;

import java.time.Instant;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Generated;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Entity
@Table(
    name = "clicks",
    indexes = @Index(name = "idx_clicks_slug_time", columnList = "slug_id, clicked_at DESC")
)
@Accessors(chain = true)
@NoArgsConstructor
@RequiredArgsConstructor
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    @NotNull
    @Column(name = "slug_id", nullable = false)
    private Long slugId;

    // net and geo
    @Column(name = "ip")
    private String ip;

    @Column(name = "country")
    private String country;

    @Column(name = "region")
    private String region;

    @Column(name = "city")
    private String city;

    @Column(name = "zip")
    private String zip;

    @Column(name = "ip_timezone")
    private String ipTimezone;

    @Column(name = "isp")
    private String isp;

    @Column(name = "org")
    private String org;

    @Column(name = "mobile")
    private Boolean mobile;

    @Column(name = "proxy")
    private Boolean proxy;

    @Column(name = "hosting")
    private Boolean hosting;

    // request headers
    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "browser")
    private String browser;

    @Column(name = "os")
    private String os;

    @Column(name = "browser_version")
    private String browserVersion;

    @Column(name = "os_version")
    private String osVersion;

    @Column(name = "referer_domain")
    private String refererDomain;

    @Column(name = "referer_url")
    private String refererUrl;

    @Column(name = "lang")
    private String lang;

    // extrapolated from headers
    @Column(name = "device_class")
    private String deviceClass;

    @ColumnDefault("false")
    @Column(name = "is_bot", nullable = false)
    private boolean isBot = false;

    // HMAC ip + user_agent + lang
    @Column(name = "visitor_hash")
    private byte[] visitorHash;

    @Generated
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "clicked_at", nullable = false, updatable = false, insertable = false)
    private Instant clickedAt;
}
