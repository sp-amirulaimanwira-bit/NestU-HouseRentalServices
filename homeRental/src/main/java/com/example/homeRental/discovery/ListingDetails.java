package com.example.homeRental.discovery;

import java.util.List;

/** Everything the public detail page shows. Photos are loaded separately through /listings/{id}/photos/{n}. */
public record ListingDetails(
        Long id,
        String title,
        String address,
        String description,
        String rent,
        String deposit,
        String distance,
        String roomType,
        List<String> facilities,
        String tenantPreference,
        String availabilityLabel,
        String availabilityTone,
        int unitsAvailable,
        String availableFrom,
        int photoCount) {
}
