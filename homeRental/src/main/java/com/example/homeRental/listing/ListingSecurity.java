package com.example.homeRental.listing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

@Configuration
class ListingSecurity {

    static final String OWNER_URL = "/owner/listings";
    static final String DEMO_LOGIN_URL = OWNER_URL + "/login";

    @Bean
    @Order(10)
    SecurityFilterChain ownerListingSecurity(HttpSecurity http, Environment environment) throws Exception {
        boolean demo = environment.matchesProfiles("listing-demo");
        http.securityMatcher(OWNER_URL, OWNER_URL + "/**");
        if (demo) {
            http.authorizeHttpRequests(requests -> requests.requestMatchers(DEMO_LOGIN_URL).permitAll()
                    .anyRequest().hasRole("OWNER"));
            http.formLogin(login -> login.loginPage(DEMO_LOGIN_URL).loginProcessingUrl(DEMO_LOGIN_URL)
                    .defaultSuccessUrl(OWNER_URL));
            http.logout(logout -> logout.logoutUrl(OWNER_URL + "/logout").logoutSuccessUrl(DEMO_LOGIN_URL));
        } else {
            http.authorizeHttpRequests(requests -> requests.anyRequest().hasRole("OWNER"));
            http.exceptionHandling(errors -> errors.authenticationEntryPoint(
                    new LoginUrlAuthenticationEntryPoint("/login")));
        }
        return http.build();
    }

    @Bean
    @Profile("listing-demo")
    UserDetailsService demoOwner(@Value("${NESTU_DEMO_OWNER_PASSWORD}") String password) {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        var owner = User.withUsername("demo-owner").password(encoder.encode(password)).roles("OWNER").build();
        return new InMemoryUserDetailsManager(owner);
    }
}
