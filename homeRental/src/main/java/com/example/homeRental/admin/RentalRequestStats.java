package com.example.homeRental.admin;

import java.util.List;
import java.util.Map;

/**
 * Integration point for Module 3 (Booking and Request Management).
 * When Module 3 provides a bean that implements this interface, the admin reports show
 * "requests by status" and "most requested listings". The admin can only READ these numbers:
 * accepting or rejecting a rental request is the owner's decision, so Module 4 has no such action.
 */
public interface RentalRequestStats {

    /** Request status name (e.g. PENDING, ACCEPTED) to number of requests. */
    Map<String, Long> countByStatus();

    /** Most requested listings, highest first. */
    List<RankedListing> mostRequested(int limit);
}
