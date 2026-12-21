package com.example.homeRental.listing;

import java.util.Optional;

/**
 * Small bridge added by the Search and Discovery module.
 * PropertyListing.photoAt() and ListingPhoto are package-private, so code outside this package
 * (the discovery module) cannot read a photo. This class lives here only to expose a read-only view.
 * It changes nothing in the owner module. If the owner module later makes ListingPhoto public,
 * this file can be deleted and DiscoveryService can read photos directly.
 */
public final class PublicListingPhotos {

    public record Photo(String contentType, byte[] data) {
    }

    private PublicListingPhotos() {
    }

    public static Optional<Photo> find(PropertyListing listing, int index) {
        if (index < 0 || index >= listing.getPhotoCount()) {
            return Optional.empty();
        }
        ListingPhoto photo = listing.photoAt(index);
        return Optional.of(new Photo(photo.contentType(), photo.data()));
    }
}
