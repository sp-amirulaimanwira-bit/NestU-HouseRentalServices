package com.example.homeRental.auth;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Module: Accounts. Sign up, login page and profile. The login itself is done by Spring Security (see AuthSecurity). */
@Controller
class AuthController {

    private final AccountService accounts;

    AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    // ---------- Login ----------

    /** Shows the login form. Messages come from the query string: ?error, ?logout, ?registered, ?suspended. */
    @GetMapping("/login")
    String loginPage() {
        return signedIn() ? "redirect:/" : "auth/login";
    }

    // ---------- Sign up ----------

    @GetMapping("/register")
    String registerPage(Model model) {
        if (signedIn()) {
            return "redirect:/";
        }
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        accounts.checkRegistration(form, result);
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            accounts.register(form);
        } catch (DataIntegrityViolationException e) {
            // Two people signed up with the same email at the same moment.
            result.rejectValue("email", "email.taken", "This email is already registered. Try logging in instead.");
            return "auth/register";
        }
        return "redirect:/login?registered";
    }

    // ---------- Profile ----------

    @GetMapping("/profile")
    String profile(Principal principal, Model model) {
        UserAccount account = accounts.find(principal.getName()).orElseThrow();
        showAccount(model, account);
        model.addAttribute("form", ProfileForm.from(account));
        model.addAttribute("pw", new PasswordForm());
        return "auth/profile";
    }

    /** "Personal Information" card: save name and phone. */
    @PostMapping("/profile")
    String saveProfile(Principal principal, @Valid @ModelAttribute("form") ProfileForm form,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        UserAccount account = accounts.find(principal.getName()).orElseThrow();
        if (result.hasErrors()) {
            showAccount(model, account);
            model.addAttribute("pw", new PasswordForm());
            return "auth/profile";
        }
        accounts.updateProfile(principal.getName(), form);
        redirect.addFlashAttribute("notice", "Profile updated successfully.");
        return "redirect:/profile";
    }

    /** "Change Password" card. */
    @PostMapping("/profile/password")
    String changePassword(Principal principal, @Valid @ModelAttribute("pw") PasswordForm pw,
                          BindingResult result, Model model, RedirectAttributes redirect) {
        UserAccount account = accounts.find(principal.getName()).orElseThrow();
        accounts.checkPasswordChange(account, pw, result);
        if (result.hasErrors()) {
            showAccount(model, account);
            model.addAttribute("form", ProfileForm.from(account));
            return "auth/profile";
        }
        accounts.changePassword(principal.getName(), pw.getNewPassword());
        redirect.addFlashAttribute("notice", "Password changed successfully.");
        return "redirect:/profile";
    }

    /** The read-only part of the profile page: email and role. */
    private static void showAccount(Model model, UserAccount account) {
        model.addAttribute("email", account.getEmail());
        model.addAttribute("roleLabel", switch (account.getRole()) {
            case STUDENT -> "STUDENT";
            case OWNER -> "LANDLORD";
            case ADMIN -> "ADMIN";
        });
    }

    private static boolean signedIn() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}
