package com.example.homeRental.admin;

/** What the administrator decides for a reported listing. */
public enum ReportResolution {
    DISMISS("Dismiss report (listing stays as it is)"),
    REQUEST_CORRECTION("Request correction (hide listing until the owner fixes and resubmits it)"),
    DEACTIVATE("Deactivate listing (remove it from public view)");

    private final String label;

    ReportResolution(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
