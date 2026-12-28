package com.example.homeRental.testlogin;

import java.security.SecureRandom;
import java.util.HexFormat;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

/**
 * TEST LOGIN ONLY. Active only with the "test-login" profile.
 * Gives a plain /login page so the existing modules (owner listing pages) can be tried before the real
 * login module exists. It handles only /login and /logout, so it does not touch the other modules' security.
 * Delete this package when the real login module is merged.
 *
 * Users: owner1 (ROLE_OWNER), student1 (ROLE_STUDENT), admin1 (ROLE_ADMIN).
 * One shared password: environment variable NESTU_TEST_PASSWORD, or a random one printed in the console at startup.
 */
@Configuration
@Profile("test-login")
class TestLoginConfig {

    private static final Log LOG = LogFactory.getLog(TestLoginConfig.class);

    @Bean
    @Order(5)   // before the owner module's chain (Order 10); this one only matches /login and /logout
    SecurityFilterChain testLoginChain(HttpSecurity http,
                                       @Value("${NESTU_TEST_PASSWORD:}") String configuredPassword) throws Exception {
        String password = configuredPassword;
        if (password.isBlank()) {
            byte[] bytes = new byte[6];
            new SecureRandom().nextBytes(bytes);
            password = HexFormat.of().formatHex(bytes);
            LOG.warn("NESTU_TEST_PASSWORD is not set. Test login password for this run: " + password);
        }
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        String hash = encoder.encode(password);
        var users = new InMemoryUserDetailsManager(
                account("owner1", hash, "OWNER"),
                account("student1", hash, "STUDENT"),
                account("admin1", hash, "ADMIN"));

        http.securityMatcher("/login", "/logout")
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .userDetailsService(users)
            .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
                    .successHandler(ownerToListings()).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    /** Owners go straight to "My Listings", admins to the admin dashboard. Everyone else goes back to the page they asked for, or Home. */
    private static AuthenticationSuccessHandler ownerToListings() {
        var fallback = new SavedRequestAwareAuthenticationSuccessHandler();
        return (request, response, authentication) -> {
            boolean owner = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_OWNER".equals(a.getAuthority()));
            boolean admin = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (owner) {
                response.sendRedirect(request.getContextPath() + "/owner/listings");
            } else if (admin) {
                response.sendRedirect(request.getContextPath() + "/admin");   // Module 4 dashboard
            } else {
                fallback.onAuthenticationSuccess(request, response, authentication);
            }
        };
    }

    private static UserDetails account(String name, String passwordHash, String role) {
        return User.withUsername(name).password(passwordHash).roles(role).build();
    }
}