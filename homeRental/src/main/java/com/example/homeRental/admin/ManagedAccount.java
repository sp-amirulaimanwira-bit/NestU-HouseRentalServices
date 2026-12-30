package com.example.homeRental.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

/**
 * Status record for every user account (student, owner, admin).
 * The key is the login name, which the other modules also use (e.g. the listing owner key).
 * Module 3 (accounts) owns registration and profiles; this table only holds what the administrator manages.
 */
@Entity
@Table(name = "managed_accounts")
public class ManagedAccount {

    @Id
    @Column(length = 100)
    private String username;

    @Version
    private Long version;

    /** STUDENT, OWNER or ADMIN (without the ROLE_ prefix). */
    @Column(nullable = false, length = 20)
    private String role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(length = 500)
    private String statusReason;

    @Column(nullable = false)
    private LocalDateTime joinedAt;

    private LocalDateTime statusChangedAt;

    protected ManagedAccount() {
    }

    public ManagedAccount(String username, String role) {
        this.username = username;
        this.role = role;
        this.joinedAt = LocalDateTime.now();
    }

    void suspend(String reason) {
        if (status == AccountStatus.SUSPENDED) {
            throw new IllegalStateException("This account is already suspended.");
        }
        status = AccountStatus.SUSPENDED;
        statusReason = reason;
        statusChangedAt = LocalDateTime.now();
    }

    void reactivate() {
        if (status == AccountStatus.ACTIVE) {
            throw new IllegalStateException("This account is already active.");
        }
        status = AccountStatus.ACTIVE;
        statusReason = null;
        statusChangedAt = LocalDateTime.now();
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isSuspended() {
        return status == AccountStatus.SUSPENDED;
    }

    public String getUsername() { return username; }
    public Long getVersion() { return version; }
    public String getRole() { return role; }
    public AccountStatus getStatus() { return status; }
    public String getStatusReason() { return statusReason; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public LocalDateTime getStatusChangedAt() { return statusChangedAt; }
}
