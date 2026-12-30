package com.example.homeRental.admin;

import com.example.homeRental.listing.ListingStatus;
import com.example.homeRental.listing.PropertyListing;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/** Read-only listing queries the administrator needs. Writes still go through the listing entity's own methods. */
public interface AdminListingQueries extends Repository<PropertyListing, Long> {

    @Query("select l from PropertyListing l order by l.id desc")
    List<PropertyListing> findAllNewestFirst();

    @Query("select l from PropertyListing l where l.status = :status order by l.id asc")
    List<PropertyListing> findByStatusOldestFirst(ListingStatus status);

    @Query("select count(l) from PropertyListing l where l.status = :status")
    long countByStatus(ListingStatus status);

    /** Rows of [status, count] for the "listings by status" report. */
    @Query("select l.status, count(l) from PropertyListing l group by l.status")
    List<Object[]> countGroupedByStatus();

    @Query("select count(l) from PropertyListing l where l.ownerKey = :ownerKey")
    long countByOwner(String ownerKey);
}
