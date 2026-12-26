package com.example.homeRental;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("!test-login")
class LoginSecurity {

    @Bean
    @Order(5)
    SecurityFilterChain loginFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/login", "/logout")
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .formLogin(login -> login.defaultSuccessUrl("/"))
                .logout(logout -> logout.logoutSuccessUrl("/"))
                .build();
    }
}
