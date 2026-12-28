package com.bglo.linktracker.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bglo.linktracker.entity.User;

// Spring Data writes the SQL for these methods based on their names
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
