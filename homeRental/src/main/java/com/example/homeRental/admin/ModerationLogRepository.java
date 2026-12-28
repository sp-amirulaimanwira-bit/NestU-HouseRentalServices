package com.example.homeRental.admin;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ModerationLogRepository extends JpaRepository<ModerationLogEntry, Long> {

    List<ModerationLogEntry> findTop8ByOrderByCreatedAtDesc();

    List<ModerationLogEntry> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime from, LocalDateTime to);

    List<ModerationLogEntry> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(String targetType, String targetId);
}
