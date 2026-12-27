package com.example.homeRental.admin;

import com.example.homeRental.listing.ListingStatus;
import com.example.homeRental.listing.PropertyListing;
import com.example.homeRental.listing.PropertyListingRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Business logic of Module 4 - Administration and Moderation.
 * The controller only reads input and chooses a view; every rule is checked here.
 */
@Service
@Transactional
public class AdminService {

    static final int MIN_REASON = 10;
    static final int MAX_REASON = 500;

    private final PropertyListingRepository listings;
    private final AdminListingQueries listingQueries;
    private final ListingReportRepository reports;
    private final ManagedAccountRepository accounts;
    private final ModerationLogRepository log;
    private final NotificationRepository notifications;
    private final ObjectProvider<RentalRequestStats> requestStats;

    public AdminService(PropertyListingRepository listings, AdminListingQueries listingQueries,
                        ListingReportRepository reports, ManagedAccountRepository accounts,
                        ModerationLogRepository log, NotificationRepository notifications,
                        ObjectProvider<RentalRequestStats> requestStats) {
        this.listings = listings;
        this.listingQueries = listingQueries;
        this.reports = reports;
        this.accounts = accounts;
        this.log = log;
        this.notifications = notifications;
        this.requestStats = requestStats;
    }

    // ------------------------------------------------------------------ dashboard

    @Transactional(readOnly = true)
    public DashboardCounts dashboardCounts() {
        return new DashboardCounts(
                listingQueries.countByStatus(ListingStatus.PENDING),
                reports.countByStatus(ReportStatus.OPEN),
                listingQueries.countByStatus(ListingStatus.APPROVED),
                listings.count(),
                accounts.count(),
                accounts.countByStatus(AccountStatus.SUSPENDED));
    }

    @Transactional(readOnly = true)
    public List<ModerationLogEntry> recentActivity() {
        return log.findTop8ByOrderByCreatedAtDesc();
    }

    // ------------------------------------------------------------------ listing review

    @Transactional(readOnly = true)
    public List<PropertyListing> listingsByStatus(ListingStatus status) {
        return status == null ? listingQueries.findAllNewestFirst() : listingQueries.findByStatusOldestFirst(status);
    }

    @Transactional(readOnly = true)
    public PropertyListing listing(Long id) {
        return listings.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found."));
    }

    @Transactional(readOnly = true)
    public List<ModerationLogEntry> listingHistory(Long id) {
        return log.findByTargetTypeAndTargetIdOrderByCreatedAtDesc("LISTING", String.valueOf(id));
    }

    @Transactional(readOnly = true)
    public List<ListingReport> openReportsFor(Long listingId) {
        return reports.findByListingIdAndStatus(listingId, ReportStatus.OPEN);
    }

    /** Approve a pending listing. It becomes visible to students (or Fully booked if it has 0 units). */
    public PropertyListing approveListing(String adminKey, Long id, Long version) {
        PropertyListing listing = lockedListing(id, version);
        requireStatus(listing, ListingStatus.PENDING, "Only listings that are pending review can be approved.");
        listing.approve();
        record(adminKey, ModerationAction.APPROVE_LISTING, listing, null);
        notifyUser(listing.getOwnerKey(), "Your listing \"" + listing.getTitle()
                + "\" was approved and is now visible to students.");
        return listing;
    }

    /** Reject a pending listing. A reason is required so the owner knows what to fix. */
    public PropertyListing rejectListing(String adminKey, Long id, Long version, String reason) {
        String why = requireReason(reason);
        PropertyListing listing = lockedListing(id, version);
        requireStatus(listing, ListingStatus.PENDING, "Only listings that are pending review can be rejected.");
        listing.reject();
        record(adminKey, ModerationAction.REJECT_LISTING, listing, why);
        notifyUser(listing.getOwnerKey(), "Your listing \"" + listing.getTitle() + "\" was rejected. Reason: " + why
                + " Please edit the listing and save it to submit it for review again.");
        return listing;
    }

    // ------------------------------------------------------------------ reported listings

    /** Called by the student "Report this listing" form. Only approved / fully booked listings can be reported. */
    public ListingReport submitReport(String studentKey, Long listingId, ReportReason reason, String details) {
        if (reason == null) {
            throw new AdminRuleException("Choose a reason for the report.");
        }
        String text = details == null ? "" : details.strip();
        if (text.length() > 1000) {
            throw new AdminRuleException("Details must be 1000 characters or fewer.");
        }
        if (reason == ReportReason.OTHER && text.length() < MIN_REASON) {
            throw new AdminRuleException("Please describe the problem (at least " + MIN_REASON + " characters) when you choose \"Other\".");
        }
        PropertyListing listing = listings.findById(listingId)
                .filter(l -> l.getStatus() == ListingStatus.APPROVED || l.getStatus() == ListingStatus.FULLY_BOOKED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found."));
        if (studentKey.equals(listing.getOwnerKey())) {
            throw new AdminRuleException("You cannot report your own listing.");
        }
        if (reports.existsByListingIdAndReporterKeyAndStatus(listingId, studentKey, ReportStatus.OPEN)) {
            throw new AdminRuleException("You have already reported this listing. An administrator will review it.");
        }
        return reports.save(new ListingReport(listing, studentKey, reason, text));
    }

    @Transactional(readOnly = true)
    public List<ListingReport> openReports() {
        return reports.findByStatusWithListing(ReportStatus.OPEN);
    }

    @Transactional(readOnly = true)
    public List<ListingReport> handledReports() {
        return reports.findHandled(ReportStatus.OPEN);
    }

    /**
     * Handle a report. Dismiss closes only this report. Taking action on the listing
     * (request correction / deactivate) closes every open report for the same listing.
     */
    public void resolveReport(String adminKey, Long reportId, ReportResolution resolution, String note) {
        if (resolution == null) {
            throw new AdminRuleException("Choose what to do with the report.");
        }
        ListingReport report = reports.findById(reportId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
        if (report.getStatus() != ReportStatus.OPEN) {
            throw new AdminRuleException("This report has already been handled.");
        }
        PropertyListing listing = report.getListing();

        if (resolution == ReportResolution.DISMISS) {
            String why = optionalNote(note);
            report.close(ReportStatus.DISMISSED, adminKey, why);
            log.save(new ModerationLogEntry(adminKey, ModerationAction.DISMISS_REPORT, "REPORT",
                    String.valueOf(report.getId()), "Report on \"" + listing.getTitle() + "\"", why));
            return;
        }

        String why = requireReason(note);
        if (listing.getStatus() == ListingStatus.INACTIVE) {
            throw new AdminRuleException("This listing is already inactive. Dismiss the report instead.");
        }
        listing.deactivate();
        ModerationAction action = resolution == ReportResolution.REQUEST_CORRECTION
                ? ModerationAction.REQUEST_CORRECTION : ModerationAction.DEACTIVATE_LISTING;
        record(adminKey, action, listing, why);
        for (ListingReport open : reports.findByListingIdAndStatus(listing.getId(), ReportStatus.OPEN)) {
            open.close(ReportStatus.ACTION_TAKEN, adminKey, action.getLabel() + ": " + why);
        }
        notifyUser(listing.getOwnerKey(), resolution == ReportResolution.REQUEST_CORRECTION
                ? "Your listing \"" + listing.getTitle() + "\" was hidden after a report and needs correction: " + why
                  + " Edit the listing, then reactivate it to send it for review again."
                : "Your listing \"" + listing.getTitle() + "\" was deactivated by an administrator. Reason: " + why);
    }

    // ------------------------------------------------------------------ user accounts

    @Transactional(readOnly = true)
    public List<ManagedAccount> accounts(String role, AccountStatus status) {
        return accounts.findAllByOrderByRoleAscUsernameAsc().stream()
                .filter(a -> role == null || role.isBlank() || a.getRole().equals(role))
                .filter(a -> status == null || a.getStatus() == status)
                .toList();
    }

    @Transactional(readOnly = true)
    public long listingCountFor(String ownerKey) {
        return listingQueries.countByOwner(ownerKey);
    }

    @Transactional(readOnly = true)
    public Optional<ManagedAccount> account(String username) {
        return accounts.findById(username);
    }

    /** Suspend a student or owner. Administrator accounts cannot be suspended here. */
    public void suspendAccount(String adminKey, String username, String reason) {
        String why = requireReason(reason);
        ManagedAccount account = existingAccount(username);
        if (account.getUsername().equals(adminKey)) {
            throw new AdminRuleException("You cannot suspend your own account.");
        }
        if (account.isAdmin()) {
            throw new AdminRuleException("Administrator accounts cannot be suspended from this page.");
        }
        try {
            account.suspend(why);
        } catch (IllegalStateException e) {
            throw new AdminRuleException(e.getMessage());
        }
        log.save(new ModerationLogEntry(adminKey, ModerationAction.SUSPEND_ACCOUNT, "ACCOUNT",
                username, username + " (" + account.getRole() + ")", why));
        notifyUser(username, "Your account was suspended by an administrator. Reason: " + why);
    }

    public void reactivateAccount(String adminKey, String username) {
        ManagedAccount account = existingAccount(username);
        try {
            account.reactivate();
        } catch (IllegalStateException e) {
            throw new AdminRuleException(e.getMessage());
        }
        log.save(new ModerationLogEntry(adminKey, ModerationAction.REACTIVATE_ACCOUNT, "ACCOUNT",
                username, username + " (" + account.getRole() + ")", null));
        notifyUser(username, "Your account was reactivated. You can sign in again.");
    }

    /** Called on every signed-in request: adds the account the first time it is seen. */
    public ManagedAccount registerIfNew(String username, String role) {
        return accounts.findById(username).orElseGet(() -> accounts.save(new ManagedAccount(username, role)));
    }

    // ------------------------------------------------------------------ reports

    @Transactional(readOnly = true)
    public List<StatusCount> listingsByStatus() {
        Map<ListingStatus, Long> counts = new EnumMap<>(ListingStatus.class);
        for (ListingStatus s : ListingStatus.values()) {
            counts.put(s, 0L);
        }
        for (Object[] row : listingQueries.countGroupedByStatus()) {
            counts.put((ListingStatus) row[0], (Long) row[1]);
        }
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        List<StatusCount> result = new ArrayList<>();
        counts.forEach((status, count) -> result.add(
                new StatusCount(status.name(), listingLabel(status), count, percent(count, total))));
        return result;
    }

    @Transactional(readOnly = true)
    public List<StatusCount> usersByRole() {
        Map<String, long[]> byRole = new LinkedHashMap<>();
        for (Object[] row : accounts.countByRoleAndStatus()) {
            long[] activeSuspended = byRole.computeIfAbsent((String) row[0], k -> new long[2]);
            activeSuspended[row[1] == AccountStatus.ACTIVE ? 0 : 1] += (Long) row[2];
        }
        long total = byRole.values().stream().mapToLong(v -> v[0] + v[1]).sum();
        List<StatusCount> result = new ArrayList<>();
        byRole.forEach((role, v) -> result.add(new StatusCount(role,
                capitalize(role) + " (" + v[1] + " suspended)", v[0] + v[1], percent(v[0] + v[1], total))));
        return result;
    }

    @Transactional(readOnly = true)
    public List<StatusCount> reportsByStatus() {
        Map<ReportStatus, Long> counts = new EnumMap<>(ReportStatus.class);
        for (ReportStatus s : ReportStatus.values()) {
            counts.put(s, 0L);
        }
        for (Object[] row : reports.countByStatus()) {
            counts.put((ReportStatus) row[0], (Long) row[1]);
        }
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        List<StatusCount> result = new ArrayList<>();
        counts.forEach((status, count) -> result.add(
                new StatusCount(status.name(), capitalize(status.name().replace('_', ' ')), count, percent(count, total))));
        return result;
    }

    @Transactional(readOnly = true)
    public List<RankedListing> mostReportedListings(int limit) {
        return reports.mostReportedListings().stream().limit(limit)
                .map(row -> new RankedListing((Long) row[0], (String) row[1], (Long) row[2]))
                .toList();
    }

    /** Requests by status from Module 3, or empty when Module 3 is not connected yet. */
    @Transactional(readOnly = true)
    public Optional<List<StatusCount>> requestsByStatus() {
        RentalRequestStats stats = requestStats.getIfAvailable();
        if (stats == null) {
            return Optional.empty();
        }
        Map<String, Long> counts = stats.countByStatus();
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return Optional.of(counts.entrySet().stream()
                .map(e -> new StatusCount(e.getKey(), capitalize(e.getKey().replace('_', ' ')),
                        e.getValue(), percent(e.getValue(), total)))
                .toList());
    }

    @Transactional(readOnly = true)
    public Optional<List<RankedListing>> mostRequestedListings(int limit) {
        RentalRequestStats stats = requestStats.getIfAvailable();
        return stats == null ? Optional.empty() : Optional.of(stats.mostRequested(limit));
    }

    /** Moderation log between two dates (inclusive). Rejects a "from" date after the "to" date. */
    @Transactional(readOnly = true)
    public List<ModerationLogEntry> moderationLog(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new AdminRuleException("The \"from\" date must be on or before the \"to\" date.");
        }
        LocalDateTime start = from == null ? LocalDateTime.of(2000, 1, 1, 0, 0) : from.atStartOfDay();
        LocalDateTime end = to == null ? LocalDateTime.now().plusDays(1) : to.plusDays(1).atStartOfDay();
        return log.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }

    // ------------------------------------------------------------------ notifications

    @Transactional(readOnly = true)
    public List<Notification> notificationsFor(String username) {
        return notifications.findByRecipientKeyOrderByCreatedAtDesc(username);
    }

    // ------------------------------------------------------------------ helpers

    private PropertyListing lockedListing(Long id, Long version) {
        PropertyListing listing = listing(id);
        if (version != null && !Objects.equals(version, listing.getVersion())) {
            throw new AdminRuleException("This listing was changed by its owner while you were reviewing it. "
                    + "Check the latest details and try again.");
        }
        return listing;
    }

    private static void requireStatus(PropertyListing listing, ListingStatus expected, String message) {
        if (listing.getStatus() != expected) {
            throw new AdminRuleException(message + " This listing is " + listing.getStatusLabel().toLowerCase() + ".");
        }
    }

    private ManagedAccount existingAccount(String username) {
        return accounts.findById(username).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found."));
    }

    static String requireReason(String reason) {
        String text = reason == null ? "" : reason.strip();
        if (text.length() < MIN_REASON) {
            throw new AdminRuleException("Enter a reason of at least " + MIN_REASON + " characters.");
        }
        if (text.length() > MAX_REASON) {
            throw new AdminRuleException("The reason must be " + MAX_REASON + " characters or fewer.");
        }
        return text;
    }

    private static String optionalNote(String note) {
        String text = note == null ? "" : note.strip();
        if (text.length() > MAX_REASON) {
            throw new AdminRuleException("The note must be " + MAX_REASON + " characters or fewer.");
        }
        return text.isEmpty() ? null : text;
    }

    private void record(String adminKey, ModerationAction action, PropertyListing listing, String reason) {
        log.save(new ModerationLogEntry(adminKey, action, "LISTING", String.valueOf(listing.getId()),
                listing.getTitle(), reason));
    }

    private void notifyUser(String username, String message) {
        notifications.save(new Notification(username, message));
    }

    private static int percent(long count, long total) {
        return total == 0 ? 0 : (int) Math.round(count * 100.0 / total);
    }

    private static String capitalize(String text) {
        String lower = text.toLowerCase();
        return lower.isEmpty() ? lower : Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static String listingLabel(ListingStatus status) {
        return switch (status) {
            case PENDING -> "Pending review";
            case APPROVED -> "Approved";
            case REJECTED -> "Rejected";
            case INACTIVE -> "Inactive";
            case FULLY_BOOKED -> "Fully booked";
        };
    }
}
