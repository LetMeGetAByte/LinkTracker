package com.bglo.linktracker.entity;

import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    name = "telemetry",
    indexes = @Index(name = "idx_telemetry_fingerprint", columnList = "fingerprint_hash")
)
public class Telemetry {

    @Id
    @Column(name = "click_id", nullable = false)
    private Long clickId;

    // collected with JS
    @Column(name = "js_timezone")
    private String jsTimezone;

    @Column(name = "utc_offset")
    private Short utcOffset;

    @Column(name = "screen_width")
    private Short screenWidth;

    @Column(name = "screen_height")
    private Short screenHeight;

    @Column(name = "webdriver_flag")
    private Boolean webdriverFlag;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hardware_hints")
    private Map<String, Object> hardwareHints;

    @Column(name = "fingerprint_hash")
    private byte[] fingerprintHash;
}
