package com.bglo.linktracker.repository;

import com.bglo.linktracker.entity.Slug;
import org.springframework.data.jpa.repository.JpaRepository;

import java.io.Serial;

public interface SlugsRepo extends JpaRepository<Slug, Integer> {

}
