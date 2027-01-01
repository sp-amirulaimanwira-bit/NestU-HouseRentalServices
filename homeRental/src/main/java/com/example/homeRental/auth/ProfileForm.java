package com.example.homeRental.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** "Personal Information" card on the profile page. The email and the role cannot be changed here. */
public class ProfileForm {

    @NotBlank(message = "Please enter your full name.")
    @Size(max = 100, message = "Name is too long (100 characters at most).")
    private String fullName;

    @NotBlank(message = "Please enter your phone number.")
    @Pattern(regexp = "^\\+?[0-9][0-9 \\-]{7,18}$", message = "Invalid phone number (e.g. 0123456789)")
    private String phone;

    static ProfileForm from(UserAccount account) {
        ProfileForm form = new ProfileForm();
        form.fullName = account.getFullName();
        form.phone = account.getPhone();
        return form;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
