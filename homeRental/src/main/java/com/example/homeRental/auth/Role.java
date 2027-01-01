package com.example.homeRental.auth;

/** The three kinds of account. Spring Security turns each one into ROLE_STUDENT, ROLE_OWNER or ROLE_ADMIN. */
public enum Role {
    STUDENT, OWNER, ADMIN;

    /** Only students and owners may register themselves. Admin accounts are created by the system. */
    public boolean selfRegistrable() {
        return this != ADMIN;
    }
}
