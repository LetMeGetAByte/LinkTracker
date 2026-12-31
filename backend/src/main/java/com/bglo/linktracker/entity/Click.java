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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "clicks",
    indexes = @Index(name = "idx_clicks_slug_time", columnList = "slug_id, clicked_at DESC")
)
public class Click {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    @Column(name = "referrer_domain")
    private String referrerDomain;

    @Column(name = "referrer_url")
    private String referrerUrl;

    @Column(name = "lang")
    private String lang;

    // extrapolated from headers
    @Column(name = "device_class")
    private String deviceClass;

    @Builder.Default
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

    public Click(Long slugId, String ip) {
        this.slugId = slugId;
        this.ip = ip;
    }
}
