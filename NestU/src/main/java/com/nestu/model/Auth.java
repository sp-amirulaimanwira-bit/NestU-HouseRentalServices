
package com.nestu.model;

public class Auth {

    public User authenticate( String username, String password) {

        // Student account
        if ("student".equals(username) &&
            "student123".equals(password)) {

            return new User(
                1,
                "student",
                "NestU Student",
                "student@nestu.com",
                "student123",
                "student"
            );
        }

        // House Owner account
        if ("owner".equals(username) &&
            "owner123".equals(password)) {

            return new User(
                2,
                "owner",
                "NestU House Owner",
                "owner@nestu.com",
                "owner123",
                "owner"
            );
        }

        // Admin account
        if ("admin".equals(username) &&
            "admin123".equals(password)) {

            return new User(
                3,
                "admin",
                "NestU Administrator",
                "admin@nestu.com",
                "admin123",
                "admin"
            );
        }

        // Invalid login
        return null;
    }
 public User register(String fullname, String username,
                         String email, String password) {

        User newUser = new User(
            4,
            username,
            fullname,
            email,
            password,
            "student"
        );

        return newUser;
    }
}

