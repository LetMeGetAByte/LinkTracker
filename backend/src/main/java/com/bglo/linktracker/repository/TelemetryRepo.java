package com.bglo.linktracker.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bglo.linktracker.entity.Telemetry;

public interface TelemetryRepo extends JpaRepository<Telemetry, Long> {
    List<Telemetry> findByFingerprintHash(byte[] fingerprintHash);

    List<Telemetry> findByClickIdIn(Collection<Long> clickIds);
}
