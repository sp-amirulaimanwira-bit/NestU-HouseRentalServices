package com.example.homeRental.auth;

/** What the navbar needs to know about the signed-in person. Public so the templates can read it. */
public record NavUser(String name, String role) {

    public boolean owner() {
        return "OWNER".equals(role);
    }

    public boolean admin() {
        return "ADMIN".equals(role);
    }
}
