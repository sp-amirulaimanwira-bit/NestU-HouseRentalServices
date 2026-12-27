package com.example.homeRental.admin;

/** One bar in a report chart, e.g. "Approved: 8 (53%)". */
public record StatusCount(String key, String label, long count, int percent) {
}
