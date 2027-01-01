package com.example.homeRental.auth;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds "navUser" to the pages of the public modules (Home, Browse, Details, and the account pages)
 * so the shared navbar can show "Hi, name" and Log Out instead of Log In and Sign Up.
 * It is limited to these packages so it does not touch the owner and admin pages.
 */
@ControllerAdvice(basePackages = {"com.example.homeRental.discovery", "com.example.homeRental.auth"})
class NavAdvice {

    private final AccountService accounts;

    NavAdvice(AccountService accounts) {
        this.accounts = accounts;
    }

    @ModelAttribute("navUser")
    NavUser navUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst().orElse("STUDENT");
        String name = accounts.find(auth.getName()).map(UserAccount::getFullName).orElse(auth.getName());
        return new NavUser(name, role);
    }
}
