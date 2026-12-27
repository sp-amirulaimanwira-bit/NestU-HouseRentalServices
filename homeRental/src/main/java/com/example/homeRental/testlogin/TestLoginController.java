package com.example.homeRental.testlogin;

import java.security.Principal;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** TEST LOGIN ONLY (profile "test-login"): shows the login form. The sign-in itself is done by Spring Security. */
@Controller
@Profile("test-login")
class TestLoginController {

    @GetMapping("/login")
    String loginPage(@RequestParam(required = false) String error,
                     @RequestParam(required = false) String logout,
                     @RequestParam(required = false) String suspended,
                     Principal principal, Model model) {
        model.addAttribute("failed", error != null);
        model.addAttribute("loggedOut", logout != null);
        model.addAttribute("suspended", suspended != null);   // set by Module 4 when an admin suspended the account
        model.addAttribute("username", principal == null ? null : principal.getName());
        return "testlogin/login";
    }
}
