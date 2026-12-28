package com.bglo.linktracker.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data writes the SQL for these methods based on their names
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
