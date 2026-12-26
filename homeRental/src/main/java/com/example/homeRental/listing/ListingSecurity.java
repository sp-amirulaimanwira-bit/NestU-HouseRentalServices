package com.example.homeRental.listing;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class ListingSecurity {

    static final String OWNER_URL = "/owner/listings";

    @Bean
    @Order(10)
    SecurityFilterChain ownerListingSecurity(HttpSecurity http) throws Exception {
        return http.securityMatcher(OWNER_URL, OWNER_URL + "/**")
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .build();
    }
}
