package com.example.homeRental.admin;

/** A listing with a count, e.g. most reported or most requested. */
public record RankedListing(Long listingId, String title, long count) {
}
