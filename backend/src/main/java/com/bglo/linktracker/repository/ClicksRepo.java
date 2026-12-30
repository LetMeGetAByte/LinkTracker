package com.bglo.linktracker.repository;


import com.bglo.linktracker.entity.Click;
import org.springframework.data.jpa.repository.JpaRepository;

import java.io.Serial;

public interface ClicksRepo extends JpaRepository<Click, Integer> {

}
