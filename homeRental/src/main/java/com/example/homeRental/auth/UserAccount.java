package com.example.homeRental.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

/**
 * A registered person (student, owner or admin).
 * The e-mail address is the login name. It is also the key the other modules use:
 * the listing owner key and the admin's user list (ManagedAccount.username) both hold this e-mail.
 */
@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    /** Lower-case, unique. */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** BCrypt hash. The plain password is never stored. */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Matric number. Not asked on the current sign-up form; kept for a later version. */
    @Column(unique = true, length = 20)
    private String studentId;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected UserAccount() {
    }

    public UserAccount(String email, String passwordHash, String fullName, String phone, Role role, String studentId) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.studentId = studentId;
    }

    void updateProfile(String fullName, String phone) {
        this.fullName = fullName;
        this.phone = phone;
    }

    void changePassword(String newHash) {
        this.passwordHash = newHash;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }
    public String getStudentId() { return studentId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
