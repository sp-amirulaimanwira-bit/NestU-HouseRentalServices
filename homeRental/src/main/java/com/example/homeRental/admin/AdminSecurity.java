package com.example.homeRental.admin;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

/**
 * Security for Module 4. Each chain matches only its own URLs, so it does not change the
 * other modules' chains (listing module = order 10, test login = order 5).
 * Not signed in -> sent to /login. Signed in with the wrong role -> 403 page.
 */
@Configuration
class AdminSecurity {

    @Bean
    @Order(20)
    SecurityFilterChain adminChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/admin", "/admin/**")
            .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("ADMIN"))
            .exceptionHandling(errors -> errors.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));
        return http.build();
    }

    @Bean
    @Order(21)
    SecurityFilterChain reportListingChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/listings/*/report")
            .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("STUDENT"))
            .exceptionHandling(errors -> errors.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));
        return http.build();
    }

    @Bean
    @Order(22)
    SecurityFilterChain notificationChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/notifications")
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .exceptionHandling(errors -> errors.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));
        return http.build();
    }
}
