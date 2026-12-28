package com.example.homeRental.admin;

import com.example.homeRental.listing.ListingForm;
import com.example.homeRental.listing.ListingStatus;
import com.example.homeRental.listing.PropertyListing;
import com.example.homeRental.listing.PropertyListingRepository;
import com.example.homeRental.listing.ListingTestData;
import com.example.homeRental.listing.RoomType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Module 4 - Administration and Moderation: business rules. */
@SpringBootTest
@Transactional
class AdminServiceTests {

    @Autowired private AdminService admin;
    @Autowired private PropertyListingRepository listings;
    @Autowired private ListingReportRepository reports;
    @Autowired private ModerationLogRepository log;
    @Autowired private NotificationRepository notifications;

    @Test
    void approvingAPendingListingMakesItVisibleLogsItAndNotifiesTheOwner() {
        PropertyListing listing = newListing("mod-owner-a", "Room near Gate A", 2);

        admin.approveListing("mod-admin", listing.getId(), listing.getVersion());

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.APPROVED);
        assertThat(admin.listingHistory(listing.getId()))
                .extracting(ModerationLogEntry::getAction).containsExactly(ModerationAction.APPROVE_LISTING);
        assertThat(notifications.findByRecipientKeyOrderByCreatedAtDesc("mod-owner-a"))
                .anySatisfy(n -> assertThat(n.getMessage()).contains("approved"));
    }

    @Test
    void approvingAListingWithNoUnitsMarksItFullyBooked() {
        PropertyListing listing = newListing("mod-owner-a", "Full studio", 0);
        admin.approveListing("mod-admin", listing.getId(), listing.getVersion());
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.FULLY_BOOKED);
    }

    @Test
    void rejectingNeedsAReasonOfAtLeastTenCharacters() {
        PropertyListing listing = newListing("mod-owner-a", "Room near Gate B", 1);

        assertThatThrownBy(() -> admin.rejectListing("mod-admin", listing.getId(), listing.getVersion(), "  bad "))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("at least 10");
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.PENDING);

        admin.rejectListing("mod-admin", listing.getId(), listing.getVersion(), "Photos do not match the description.");
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.REJECTED);
        assertThat(notifications.findByRecipientKeyOrderByCreatedAtDesc("mod-owner-a"))
                .anySatisfy(n -> assertThat(n.getMessage()).contains("Photos do not match"));
    }

    @Test
    void onlyPendingListingsCanBeReviewed() {
        PropertyListing listing = newListing("mod-owner-a", "Room near Gate C", 1);
        admin.approveListing("mod-admin", listing.getId(), listing.getVersion());

        assertThatThrownBy(() -> admin.approveListing("mod-admin", listing.getId(), null))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("pending review");
        assertThatThrownBy(() -> admin.rejectListing("mod-admin", listing.getId(), null, "Not allowed after approval."))
                .isInstanceOf(AdminRuleException.class);
    }

    @Test
    void aStaleVersionFromTheReviewPageIsRefused() {
        PropertyListing listing = newListing("mod-owner-a", "Room near Gate D", 1);
        long staleVersion = listing.getVersion() - 1;
        assertThatThrownBy(() -> admin.approveListing("mod-admin", listing.getId(), staleVersion))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("changed by its owner");
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.PENDING);
    }

    @Test
    void reportsAreValidatedAndDeactivatingClosesEveryOpenReportOnTheListing() {
        PropertyListing listing = approvedListing("mod-owner-b", "Reported room");
        admin.submitReport("mod-student-1", listing.getId(), ReportReason.ALREADY_RENTED, "Already taken.");
        admin.submitReport("mod-student-2", listing.getId(), ReportReason.SUSPICIOUS, "Asked for money first.");

        assertThatThrownBy(() -> admin.submitReport("mod-student-1", listing.getId(), ReportReason.SUSPICIOUS, ""))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("already reported");
        assertThatThrownBy(() -> admin.submitReport("mod-owner-b", listing.getId(), ReportReason.SUSPICIOUS, ""))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("own listing");
        assertThatThrownBy(() -> admin.submitReport("mod-student-3", listing.getId(), ReportReason.OTHER, "short"))
                .isInstanceOf(AdminRuleException.class);

        List<ListingReport> open = reports.findByListingIdAndStatus(listing.getId(), ReportStatus.OPEN);
        assertThat(open).hasSize(2);

        assertThatThrownBy(() -> admin.resolveReport("mod-admin", open.get(0).getId(), ReportResolution.DEACTIVATE, ""))
                .isInstanceOf(AdminRuleException.class);   // a reason is required to hide a listing

        admin.resolveReport("mod-admin", open.get(0).getId(), ReportResolution.DEACTIVATE,
                "Owner confirmed the room is no longer available.");

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.INACTIVE);
        assertThat(reports.findByListingIdAndStatus(listing.getId(), ReportStatus.OPEN)).isEmpty();
        assertThat(reports.findByListingIdAndStatus(listing.getId(), ReportStatus.ACTION_TAKEN)).hasSize(2);
    }

    @Test
    void dismissingAReportLeavesTheListingUnchanged() {
        PropertyListing listing = approvedListing("mod-owner-b", "Fine room");
        ListingReport report = admin.submitReport("mod-student-1", listing.getId(), ReportReason.MISLEADING_INFORMATION, "");

        admin.resolveReport("mod-admin", report.getId(), ReportResolution.DISMISS, "Checked: details are correct.");

        assertThat(report.getStatus()).isEqualTo(ReportStatus.DISMISSED);
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.APPROVED);
        assertThatThrownBy(() -> admin.resolveReport("mod-admin", report.getId(), ReportResolution.DISMISS, ""))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("already been handled");
    }

    @Test
    void pendingListingsCannotBeReported() {
        PropertyListing listing = newListing("mod-owner-b", "Hidden room", 1);
        assertThatThrownBy(() -> admin.submitReport("mod-student-1", listing.getId(), ReportReason.SUSPICIOUS, ""))
                .hasMessageContaining("not found");
    }

    @Test
    void accountSuspensionRules() {
        admin.registerIfNew("mod-admin", "ADMIN");
        admin.registerIfNew("mod-admin-2", "ADMIN");
        admin.registerIfNew("mod-student-9", "STUDENT");

        assertThatThrownBy(() -> admin.suspendAccount("mod-admin", "mod-admin", "Testing self suspension."))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("your own account");
        assertThatThrownBy(() -> admin.suspendAccount("mod-admin", "mod-admin-2", "Testing admin suspension."))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("Administrator accounts");
        assertThatThrownBy(() -> admin.suspendAccount("mod-admin", "mod-student-9", "spam"))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("at least 10");

        admin.suspendAccount("mod-admin", "mod-student-9", "Posted fake reports repeatedly.");
        assertThat(admin.account("mod-student-9")).get().extracting(ManagedAccount::getStatus)
                .isEqualTo(AccountStatus.SUSPENDED);
        assertThatThrownBy(() -> admin.suspendAccount("mod-admin", "mod-student-9", "Posted fake reports again."))
                .isInstanceOf(AdminRuleException.class).hasMessageContaining("already suspended");

        admin.reactivateAccount("mod-admin", "mod-student-9");
        assertThat(admin.account("mod-student-9")).get().extracting(ManagedAccount::getStatus)
                .isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void reportsCountListingsByStatusAndTheLogRejectsABackwardsDateRange() {
        long before = count(admin.listingsByStatus(), "PENDING");
        newListing("mod-owner-c", "Count me", 1);
        assertThat(count(admin.listingsByStatus(), "PENDING")).isEqualTo(before + 1);

        assertThatThrownBy(() -> admin.moderationLog(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1)))
                .isInstanceOf(AdminRuleException.class);
        assertThat(admin.requestsByStatus()).isEmpty();   // Module 3 not connected in this build
    }

    // ------------------------------------------------------------------ helpers

    private PropertyListing newListing(String owner, String title, int units) {
        return ListingTestData.save(listings, owner, new ListingForm(title, "12 Jalan Pendidikan " + title,
                "Room near campus", new BigDecimal("2.50"), new BigDecimal("500.00"), new BigDecimal("500.00"),
                RoomType.STUDIO, "WiFi", "", "+60 123456789", units, LocalDate.of(2027, 1, 1), null));
    }

    private PropertyListing approvedListing(String owner, String title) {
        PropertyListing listing = newListing(owner, title, 1);
        admin.approveListing("mod-admin", listing.getId(), listing.getVersion());
        listings.flush();
        return listing;
    }

    private static long count(List<StatusCount> rows, String key) {
        return rows.stream().filter(r -> r.key().equals(key)).mapToLong(StatusCount::count).sum();
    }
}
