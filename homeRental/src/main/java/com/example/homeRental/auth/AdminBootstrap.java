package com.example.homeRental.auth;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Admin accounts cannot be self-registered, so the system creates one at start-up when these
 * environment variables are set (nothing is created if they are missing, and the password is never logged):
 *   NESTU_ADMIN_EMAIL      e.g. admin@nestu.local
 *   NESTU_ADMIN_PASSWORD   at least 8 characters
 *   NESTU_ADMIN_NAME       optional display name
 */
@Component
class AdminBootstrap implements ApplicationRunner {

    private static final Log LOG = LogFactory.getLog(AdminBootstrap.class);

    private final AccountService accounts;
    private final String email;
    private final String password;
    private final String name;

    AdminBootstrap(AccountService accounts,
                   @Value("${NESTU_ADMIN_EMAIL:}") String email,
                   @Value("${NESTU_ADMIN_PASSWORD:}") String password,
                   @Value("${NESTU_ADMIN_NAME:NestU Administrator}") String name) {
        this.accounts = accounts;
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        if (password.length() < 8) {
            LOG.warn("NESTU_ADMIN_PASSWORD is shorter than 8 characters, so no admin account was created.");
            return;
        }
        if (accounts.createAdminIfMissing(email, password, name)) {
            LOG.info("Admin account created for " + email.trim().toLowerCase());
        }
    }
}
