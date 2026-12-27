package com.example.homeRental.listing;

/**
 * TEST HELPER ONLY. Lets tests in other packages (e.g. Module 4 admin tests) create a listing,
 * because the listing constructor is package-private. New listings start as PENDING, like real ones.
 */
public final class ListingTestData {

    private ListingTestData() {
    }

    public static PropertyListing save(PropertyListingRepository repository, String ownerKey, ListingForm form) {
        return repository.saveAndFlush(new PropertyListing(ownerKey, form));
    }
}
