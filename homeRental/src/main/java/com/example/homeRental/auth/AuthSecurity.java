package com.example.homeRental.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

/**
 * Login and logout for the whole site.
 * This is the LAST chain (order 100): the owner chain (10) and the admin chains (20-22) match their own
 * URLs first, so they are not changed. Every other URL ends up here, which also means public pages such as
 * Home and Browse can see who is signed in (the navbar shows the name). Only /profile needs a login.
 */
@Configuration
class AuthSecurity {

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();   // BCrypt
    }

    @Bean
    @Order(100)
    SecurityFilterChain authChain(HttpSecurity http, AccountUserDetailsService users) throws Exception {
        http.userDetailsService(users)
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/profile", "/profile/**").authenticated()
                    .anyRequest().permitAll())
            .formLogin(form -> form
                    .loginPage("/login").loginProcessingUrl("/login")
                    .failureUrl("/login?error")
                    .successHandler(roleAwareSuccess())
                    .permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    /** Owners go to "My Listings", admins to the dashboard. Students go back to the page they asked for, or Home. */
    private static AuthenticationSuccessHandler roleAwareSuccess() {
        var fallback = new SavedRequestAwareAuthenticationSuccessHandler();
        return (request, response, authentication) -> {
            boolean owner = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_OWNER".equals(a.getAuthority()));
            boolean admin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (owner) {
                response.sendRedirect(request.getContextPath() + "/owner/listings");
            } else if (admin) {
                response.sendRedirect(request.getContextPath() + "/admin");
            } else {
                fallback.onAuthenticationSuccess(request, response, authentication);
            }
        };
    }
}
