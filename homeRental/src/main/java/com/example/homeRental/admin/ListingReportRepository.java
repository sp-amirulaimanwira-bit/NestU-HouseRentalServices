package com.example.homeRental.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ListingReportRepository extends JpaRepository<ListingReport, Long> {

    @Query("select r from ListingReport r join fetch r.listing where r.status = :status order by r.createdAt asc")
    List<ListingReport> findByStatusWithListing(ReportStatus status);

    @Query("select r from ListingReport r join fetch r.listing where r.status <> :open order by r.resolvedAt desc")
    List<ListingReport> findHandled(ReportStatus open);

    List<ListingReport> findByListingIdAndStatus(Long listingId, ReportStatus status);

    boolean existsByListingIdAndReporterKeyAndStatus(Long listingId, String reporterKey, ReportStatus status);

    long countByStatus(ReportStatus status);

    /** Rows of [status, count] for the reports summary. */
    @Query("select r.status, count(r) from ListingReport r group by r.status")
    List<Object[]> countByStatus();

    /** Rows of [listing id, listing title, report count], most reported first. */
    @Query("select r.listing.id, r.listing.title, count(r) from ListingReport r "
            + "group by r.listing.id, r.listing.title order by count(r) desc")
    List<Object[]> mostReportedListings();
}
