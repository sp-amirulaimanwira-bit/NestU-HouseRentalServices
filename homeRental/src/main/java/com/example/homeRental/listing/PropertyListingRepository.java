package com.example.homeRental.listing;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyListingRepository extends JpaRepository<PropertyListing, Long> {

    List<PropertyListing> findByOwnerKeyOrderByIdDesc(String ownerKey);

    Optional<PropertyListing> findByIdAndOwnerKey(Long id, String ownerKey);

    Optional<PropertyListing> findByOwnerKeyAndTitleKeyAndAddressKey(
            String ownerKey, String titleKey, String addressKey);

    List<PropertyListing> findByStatusOrderByIdDesc(ListingStatus status);

    Optional<PropertyListing> findByIdAndStatus(Long id, ListingStatus status);
}
