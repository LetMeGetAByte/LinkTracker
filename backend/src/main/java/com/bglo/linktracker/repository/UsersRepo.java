package com.bglo.linktracker.repository;

import com.bglo.linktracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.io.Serial;

public interface UsersRepo extends JpaRepository<User, Integer> {

}
