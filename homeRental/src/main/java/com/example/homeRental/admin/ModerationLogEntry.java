package com.example.homeRental.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Audit trail: who did what, to which listing/account/report, and why. */
@Entity
@Table(name = "moderation_log")
public class ModerationLogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String adminKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ModerationAction action;

    /** LISTING, ACCOUNT or REPORT. */
    @Column(nullable = false, length = 20)
    private String targetType;

    @Column(nullable = false, length = 100)
    private String targetId;

    @Column(nullable = false, length = 200)
    private String targetLabel;

    @Column(length = 500)
    private String reason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected ModerationLogEntry() {
    }

    ModerationLogEntry(String adminKey, ModerationAction action, String targetType, String targetId,
                       String targetLabel, String reason) {
        this.adminKey = adminKey;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.targetLabel = targetLabel;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getAdminKey() { return adminKey; }
    public ModerationAction getAction() { return action; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getTargetLabel() { return targetLabel; }
    public String getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
