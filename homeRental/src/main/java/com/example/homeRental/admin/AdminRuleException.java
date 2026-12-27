package com.example.homeRental.admin;

/** A business rule was broken (e.g. missing reason). The controller shows the message to the admin. */
public class AdminRuleException extends RuntimeException {

    public AdminRuleException(String message) {
        super(message);
    }
}
