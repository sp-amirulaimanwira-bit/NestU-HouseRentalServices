package com.example.homeRental.admin;

import com.example.homeRental.listing.ListingStatus;
import com.example.homeRental.listing.PropertyListingRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * TEST DATA ONLY. Runs only with the "admin-demo" profile (use together with "test-login" and "search-demo").
 * Adds the test accounts to the admin's user list and two open reports on approved sample listings,
 * so the moderation screens have something to show. All names are fake.
 * Runs after start-up (ApplicationReadyEvent) so the search-demo listings already exist.
 */
@Component
@Profile("admin-demo")
class AdminDemoData {

    private final ManagedAccountRepository accounts;
    private final PropertyListingRepository listings;
    private final ListingReportRepository reports;

    AdminDemoData(ManagedAccountRepository accounts, PropertyListingRepository listings,
                  ListingReportRepository reports) {
        this.accounts = accounts;
        this.listings = listings;
        this.reports = reports;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        if (accounts.count() > 0) {
            return;   // already seeded
        }
        accounts.saveAll(List.of(
                new ManagedAccount("admin1", "ADMIN"),
                new ManagedAccount("owner1", "OWNER"),
                new ManagedAccount("sample-owner", "OWNER"),
                new ManagedAccount("student1", "STUDENT"),
                new ManagedAccount("student2", "STUDENT"),
                new ManagedAccount("student3", "STUDENT")));

        var approved = listings.findByStatusOrderByIdDesc(ListingStatus.APPROVED);
        if (approved.size() >= 2) {
            reports.save(new ListingReport(approved.get(0), "student2", ReportReason.ALREADY_RENTED,
                    "I called the owner and the room was already rented last month."));
            reports.save(new ListingReport(approved.get(0), "student3", ReportReason.MISLEADING_INFORMATION,
                    "Photos do not match the actual room."));
            reports.save(new ListingReport(approved.get(1), "student2", ReportReason.SUSPICIOUS,
                    "Owner asked for the deposit before any viewing."));
        }
    }
}
