package com.example.homeRental.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.util.Locale;
import java.util.Optional;

/** Business rules for sign up, profile and password. Controllers call this; it never touches HTTP. */
@Service
@Transactional
public class AccountService {

    private final UserAccountRepository accounts;
    private final PasswordEncoder encoder;

    AccountService(UserAccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public Optional<UserAccount> find(String email) {
        return email == null ? Optional.empty() : accounts.findByEmail(normalise(email));
    }

    /** Checks the sign-up rules that need more than one field or the database. Adds any problems to the result. */
    @Transactional(readOnly = true)
    public void checkRegistration(RegisterForm form, BindingResult result) {
        Role role = parseRole(form.getRole());
        if (role == null || !role.selfRegistrable()) {
            result.rejectValue("role", "role.invalid", "Please choose Student or Landlord.");
        }
        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (!result.hasFieldErrors("email") && accounts.existsByEmail(normalise(form.getEmail()))) {
            result.rejectValue("email", "email.taken", "This email is already registered. Try logging in instead.");
        }
    }

    public UserAccount register(RegisterForm form) {
        Role role = parseRole(form.getRole());
        if (role == null || !role.selfRegistrable()) {
            throw new IllegalArgumentException("Role cannot be self-registered: " + form.getRole());
        }
        return accounts.save(new UserAccount(normalise(form.getEmail()), encoder.encode(form.getPassword()),
                clean(form.getFullName()), clean(form.getPhone()), role, null));
    }

    public void updateProfile(String email, ProfileForm form) {
        UserAccount account = accounts.findByEmail(normalise(email)).orElseThrow();
        account.updateProfile(clean(form.getFullName()), clean(form.getPhone()));
    }

    /** Checks the "Change Password" rules: the current password must be right and the two new ones must match. */
    @Transactional(readOnly = true)
    public void checkPasswordChange(UserAccount account, PasswordForm form, BindingResult result) {
        if (!result.hasFieldErrors("currentPassword")
                && !encoder.matches(form.getCurrentPassword(), account.getPasswordHash())) {
            result.rejectValue("currentPassword", "password.wrong", "Current password is incorrect.");
        }
        if (!result.hasFieldErrors("newPassword") && !result.hasFieldErrors("confirmPassword")
                && !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
    }

    public void changePassword(String email, String newPassword) {
        UserAccount account = accounts.findByEmail(normalise(email)).orElseThrow();
        account.changePassword(encoder.encode(newPassword));
    }

    /** Creates an administrator if none with this e-mail exists. Used at start-up only (see AdminBootstrap). */
    public boolean createAdminIfMissing(String email, String password, String fullName) {
        String key = normalise(email);
        if (accounts.existsByEmail(key)) {
            return false;
        }
        accounts.save(new UserAccount(key, encoder.encode(password), fullName, "-", Role.ADMIN, null));
        return true;
    }

    static String normalise(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static Role parseRole(String value) {
        try {
            return value == null ? null : Role.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
