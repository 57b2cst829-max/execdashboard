package com.mil.dashboard.execdashboard.repository;

import com.mil.dashboard.execdashboard.entity.Command;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandRepository extends JpaRepository<Command, Long> {
}