package com.bglo.linktracker.repository;

import com.bglo.linktracker.entity.Slug;
import org.springframework.data.jpa.repository.JpaRepository;


public interface SlugsRepo extends JpaRepository<Slug, Integer> {

}
