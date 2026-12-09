package com.example.homeRental.listing;

import java.util.List;
import java.util.Objects;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
class PropertyListingService {

    static final String DUPLICATE_MESSAGE = "You already have a listing with this title and address.";

    private final PropertyListingRepository listings;

    PropertyListingService(PropertyListingRepository listings) {
        this.listings = listings;
    }

    List<PropertyListing> findOwnListings(String ownerKey) {
        return listings.findByOwnerKeyOrderByIdDesc(ownerKey);
    }

    PropertyListing findOwnListing(String ownerKey, long id) {
        return listings.findByIdAndOwnerKey(id, ownerKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    int countPhotos(String ownerKey, long id) {
        return findOwnListing(ownerKey, id).getPhotoCount();
    }

    ListingPhoto findPhoto(String ownerKey, long id, int index) {
        var listing = findOwnListing(ownerKey, id);
        if (index < 0 || index >= listing.getPhotoCount()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return listing.photoAt(index);
    }

    @Transactional
    void create(String ownerKey, ListingForm form, List<ListingPhoto> photos) {
        checkDuplicate(ownerKey, null, form);
        var listing = new PropertyListing(ownerKey, form);
        listing.replacePhotos(photos);
        listings.saveAndFlush(listing);
    }

    @Transactional
    void edit(String ownerKey, long id, ListingForm form, List<ListingPhoto> photos, boolean clearPhotos) {
        var listing = findOwnListing(ownerKey, id);
        checkVersion(listing, form.version());
        checkDuplicate(ownerKey, id, form);
        listing.apply(form);
        if (clearPhotos || !photos.isEmpty()) {
            listing.replacePhotos(photos);
        }
        listings.flush();
    }

    @Transactional
    void updateAvailability(String ownerKey, long id, AvailabilityForm form) {
        var listing = findOwnListing(ownerKey, id);
        checkVersion(listing, form.version());
        listing.setAvailability(form.unitsAvailable(), form.availableFrom());
    }

    @Transactional
    void changeActiveState(String ownerKey, long id, long version, boolean activate) {
        var listing = findOwnListing(ownerKey, id);
        checkVersion(listing, version);
        if (activate && listing.getStatus() == ListingStatus.INACTIVE) {
            listing.reactivate();
        }
        if (!activate && listing.getStatus() != ListingStatus.INACTIVE) {
            listing.deactivate();
        }
    }

    private void checkDuplicate(String ownerKey, Long id, ListingForm form) {
        listings.findByOwnerKeyAndTitleKeyAndAddressKey(ownerKey,
                        PropertyListing.normalize(form.title()), PropertyListing.normalize(form.address()))
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateListingException();
                });
    }

    private void checkVersion(PropertyListing listing, Long submittedVersion) {
        if (submittedVersion == null || !Objects.equals(listing.getVersion(), submittedVersion)) {
            throw new OptimisticLockingFailureException("Listing changed");
        }
    }

    static class DuplicateListingException extends RuntimeException {
        DuplicateListingException() {
            super(DUPLICATE_MESSAGE);
        }
    }
}
