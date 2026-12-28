package com.example.homeRental.admin;

/** Why a student reported a listing. */
public enum ReportReason {
    MISLEADING_INFORMATION("Misleading or wrong information"),
    ALREADY_RENTED("Already rented / not available"),
    SUSPICIOUS("Suspicious or possible scam"),
    INAPPROPRIATE("Inappropriate content or photos"),
    OTHER("Other");

    private final String label;

    ReportReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
