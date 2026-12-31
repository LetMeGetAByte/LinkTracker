package com.bglo.linktracker.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bglo.linktracker.entity.Click;

public interface ClicksRepo extends JpaRepository<Click, Long> {
    List<Click> findBySlugIdOrderByClickedAtDesc(Long slugId);

    List<Click> findBySlugIdAndClickedAtBetweenOrderByClickedAtDesc(Long slugId, Instant start, Instant end);

    long countBySlugId(Long slugId);

    long countBySlugIdAndClickedAtBetween(Long slugId, Instant start, Instant end);

    long countBySlugIdAndIsBotFalse(Long slugId);
}