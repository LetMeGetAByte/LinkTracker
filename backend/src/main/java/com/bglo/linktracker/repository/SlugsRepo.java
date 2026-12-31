package com.bglo.linktracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bglo.linktracker.entity.Slug;

public interface SlugsRepo extends JpaRepository<Slug, Long> {
    Optional<Slug> findBySlug(String slug);
    
    Optional<Slug> findBySlugAndCreatedBy(String slug, Long createdBy);

    boolean existsBySlug(String slug);

    List<Slug> findByCreatedBy(Long createdBy);

    List<Slug> findByCreatedByOrderByCreatedAtDesc(Long createdBy);
}
