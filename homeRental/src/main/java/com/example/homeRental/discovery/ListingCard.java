package com.example.homeRental.discovery;

/**
 * What one result card needs. Values are already formatted for display, so the template
 * stays simple. Public (not package-private) so Thymeleaf can call the accessors.
 *
 * @param availabilityTone "ok" (available), "soon" (available from a later date) or "off" (fully booked)
 */
public record ListingCard(
        Long id,
        String title,
        String address,
        String rent,
        String distance,
        String roomType,
        String availabilityLabel,
        String availabilityTone) {
}
