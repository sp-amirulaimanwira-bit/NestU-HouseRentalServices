package com.example.homeRental.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Sign-up form (mock-up: role, full name, email, phone, password, confirm). Rules that need the database are in AccountService. */
public class RegisterForm {

    @NotBlank(message = "Please enter your full name.")
    @Size(max = 100, message = "Name is too long (100 characters at most).")
    private String fullName;

    @NotBlank(message = "Please enter your email.")
    @Email(message = "Invalid email address.")
    @Size(max = 100, message = "Email is too long (100 characters at most).")
    private String email;

    @NotBlank(message = "Please enter your phone number.")
    @Pattern(regexp = "^\\+?[0-9][0-9 \\-]{7,18}$", message = "Invalid phone number (e.g. 0123456789)")
    private String phone;

    @NotBlank(message = "Please choose a password.")
    @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).*$", message = "Password needs at least one letter and one number.")
    private String password;

    @NotBlank(message = "Please confirm your password.")
    private String confirmPassword;

    @NotBlank(message = "Please choose Student or Landlord.")
    private String role = "STUDENT";

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
