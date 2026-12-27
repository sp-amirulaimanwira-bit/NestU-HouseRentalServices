package com.example.homeRental.admin;

/** Numbers on the admin dashboard cards. */
public record DashboardCounts(long pendingListings, long openReports, long approvedListings,
                              long totalListings, long totalAccounts, long suspendedAccounts) {
}
