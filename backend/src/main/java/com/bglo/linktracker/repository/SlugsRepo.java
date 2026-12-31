package com.bglo.linktracker.repository;

import com.bglo.linktracker.entity.Slug;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SlugsRepo extends JpaRepository<Slug, Integer> {
    Optional<Slug> findBySlug(String slug);
}
