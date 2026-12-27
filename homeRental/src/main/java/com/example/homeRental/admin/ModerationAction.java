package com.example.homeRental.admin;

/** Every administrator action written to the moderation log. */
public enum ModerationAction {
    APPROVE_LISTING("Approved listing"),
    REJECT_LISTING("Rejected listing"),
    DEACTIVATE_LISTING("Deactivated listing"),
    REQUEST_CORRECTION("Requested correction"),
    DISMISS_REPORT("Dismissed report"),
    SUSPEND_ACCOUNT("Suspended account"),
    REACTIVATE_ACCOUNT("Reactivated account");

    private final String label;

    ModerationAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
