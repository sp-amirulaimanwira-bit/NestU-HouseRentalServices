package com.example.homeRental.admin;

import com.example.homeRental.listing.ListingStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Controller of Module 4 - Administration and Moderation. Every URL needs ROLE_ADMIN (see AdminSecurity).
 * GET methods put data in the Model and return a Thymeleaf view; POST methods call AdminService and
 * redirect back with a success or error message (Post/Redirect/Get).
 */
@Controller
@RequestMapping("/admin")
class AdminController {

    private final AdminService service;

    AdminController(AdminService service) {
        this.service = service;
    }

    /** Signed-in administrator's name, shown in the navigation bar of every admin page. */
    @ModelAttribute("adminName")
    String adminName(Principal admin) {
        return admin == null ? "" : admin.getName();
    }

    // ---------------------------------------------------------------- dashboard

    @GetMapping
    String dashboard(Model model) {
        model.addAttribute("counts", service.dashboardCounts());
        model.addAttribute("pending", service.listingsByStatus(ListingStatus.PENDING).stream().limit(5).toList());
        model.addAttribute("recent", service.recentActivity());
        return "admin/dashboard";
    }

    // ---------------------------------------------------------------- listing review

    @GetMapping("/listings")
    String listings(@RequestParam(defaultValue = "PENDING") String status, Model model) {
        ListingStatus filter = parseListingStatus(status);
        model.addAttribute("listings", service.listingsByStatus(filter));
        model.addAttribute("status", filter == null ? "ALL" : filter.name());
        model.addAttribute("statuses", ListingStatus.values());
        return "admin/listings";
    }

    @GetMapping("/listings/{id}")
    String listing(@PathVariable Long id, Model model) {
        model.addAttribute("listing", service.listing(id));
        model.addAttribute("history", service.listingHistory(id));
        model.addAttribute("openReports", service.openReportsFor(id));
        return "admin/listing-detail";
    }

    @PostMapping("/listings/{id}/approve")
    String approve(@PathVariable Long id, @RequestParam(required = false) Long version,
                   Principal admin, RedirectAttributes flash) {
        try {
            var listing = service.approveListing(admin.getName(), id, version);
            flash.addFlashAttribute("success", "\"" + listing.getTitle() + "\" was approved. New status: "
                    + listing.getStatusLabel() + ". The owner has been notified.");
            return "redirect:/admin/listings";
        } catch (AdminRuleException | ObjectOptimisticLockingFailureException e) {
            flash.addFlashAttribute("error", message(e));
            return "redirect:/admin/listings/" + id;
        }
    }

    @PostMapping("/listings/{id}/reject")
    String reject(@PathVariable Long id, @RequestParam(required = false) Long version,
                  @RequestParam(defaultValue = "") String reason, Principal admin, RedirectAttributes flash) {
        try {
            var listing = service.rejectListing(admin.getName(), id, version, reason);
            flash.addFlashAttribute("success", "\"" + listing.getTitle() + "\" was rejected. The owner has been notified.");
            return "redirect:/admin/listings";
        } catch (AdminRuleException | ObjectOptimisticLockingFailureException e) {
            flash.addFlashAttribute("error", message(e));
            flash.addFlashAttribute("rejectReason", reason);
            return "redirect:/admin/listings/" + id;
        }
    }

    // ---------------------------------------------------------------- reported listings

    @GetMapping("/reported")
    String reported(Model model) {
        model.addAttribute("openReports", service.openReports());
        model.addAttribute("handled", service.handledReports().stream().limit(20).toList());
        model.addAttribute("resolutions", ReportResolution.values());
        return "admin/reported";
    }

    @PostMapping("/reported/{id}")
    String resolve(@PathVariable Long id, @RequestParam(required = false) ReportResolution resolution,
                   @RequestParam(defaultValue = "") String note, Principal admin, RedirectAttributes flash) {
        try {
            service.resolveReport(admin.getName(), id, resolution, note);
            flash.addFlashAttribute("success", "Report #" + id + " handled: " + resolution.getLabel().split(" \\(")[0] + ".");
        } catch (AdminRuleException | ObjectOptimisticLockingFailureException e) {
            flash.addFlashAttribute("error", "Report #" + id + ": " + message(e));
            flash.addFlashAttribute("failedReportId", id);
            flash.addFlashAttribute("failedNote", note);
        }
        return "redirect:/admin/reported";
    }

    // ---------------------------------------------------------------- user accounts

    @GetMapping("/users")
    String users(@RequestParam(required = false) String role, @RequestParam(required = false) String status,
                 Model model) {
        AccountStatus statusFilter = Arrays.stream(AccountStatus.values())
                .filter(s -> s.name().equals(status)).findFirst().orElse(null);
        String roleFilter = role != null && List.of("STUDENT", "OWNER", "ADMIN").contains(role) ? role : "";   // List.of rejects null
        var list = service.accounts(roleFilter, statusFilter);
        model.addAttribute("accounts", list);
        model.addAttribute("listingCounts", list.stream().collect(java.util.stream.Collectors.toMap(
                ManagedAccount::getUsername, a -> "OWNER".equals(a.getRole()) ? service.listingCountFor(a.getUsername()) : 0L)));
        model.addAttribute("role", roleFilter);
        model.addAttribute("status", statusFilter == null ? "" : statusFilter.name());
        return "admin/users";
    }

    @PostMapping("/users/{username}/suspend")
    String suspend(@PathVariable String username, @RequestParam(defaultValue = "") String reason,
                   Principal admin, RedirectAttributes flash) {
        try {
            service.suspendAccount(admin.getName(), username, reason);
            flash.addFlashAttribute("success", username + " was suspended and can no longer use the site.");
        } catch (AdminRuleException | ObjectOptimisticLockingFailureException e) {
            flash.addFlashAttribute("error", username + ": " + message(e));
            flash.addFlashAttribute("failedUser", username);
            flash.addFlashAttribute("failedReason", reason);
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{username}/reactivate")
    String reactivate(@PathVariable String username, Principal admin, RedirectAttributes flash) {
        try {
            service.reactivateAccount(admin.getName(), username);
            flash.addFlashAttribute("success", username + " was reactivated.");
        } catch (AdminRuleException | ObjectOptimisticLockingFailureException e) {
            flash.addFlashAttribute("error", username + ": " + message(e));
        }
        return "redirect:/admin/users";
    }

    // ---------------------------------------------------------------- reports and log

    @GetMapping("/summary")
    String summary(Model model) {
        model.addAttribute("listingStats", service.listingsByStatus());
        model.addAttribute("userStats", service.usersByRole());
        model.addAttribute("reportStats", service.reportsByStatus());
        model.addAttribute("mostReported", service.mostReportedListings(5));
        model.addAttribute("requestStats", service.requestsByStatus().orElse(null));
        model.addAttribute("mostRequested", service.mostRequestedListings(5).orElse(null));
        return "admin/summary";
    }

    /** Exports the "listings by status" report and every listing as a CSV file that opens in Excel. */
    @GetMapping("/summary/listings.csv")
    ResponseEntity<byte[]> exportListings() {
        StringBuilder csv = new StringBuilder("Status,Count\r\n");
        for (StatusCount row : service.listingsByStatus()) {
            csv.append(csvCell(row.label())).append(',').append(row.count()).append("\r\n");
        }
        csv.append("\r\nID,Title,Owner,Status,Monthly rent (RM),Units available\r\n");
        for (var l : service.listingsByStatus(null)) {
            csv.append(l.getId()).append(',').append(csvCell(l.getTitle())).append(',')
               .append(csvCell(l.getOwnerKey())).append(',').append(csvCell(l.getStatusLabel())).append(',')
               .append(l.getMonthlyRent()).append(',').append(l.getUnitsAvailable()).append("\r\n");
        }
        byte[] body = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);   // BOM so Excel reads UTF-8
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"nestu-listings-report.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(body);
    }

    @GetMapping("/log")
    String moderationLog(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         Model model) {
        try {
            model.addAttribute("entries", service.moderationLog(from, to));
        } catch (AdminRuleException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("entries", List.of());
        }
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "admin/log";
    }

    // ---------------------------------------------------------------- helpers

    private static ListingStatus parseListingStatus(String value) {
        return Arrays.stream(ListingStatus.values()).filter(s -> s.name().equals(value)).findFirst().orElse(null);
    }

    private static String message(RuntimeException e) {
        return e instanceof ObjectOptimisticLockingFailureException
                ? "Someone else changed this record at the same time. Reload the page and try again."
                : e.getMessage();
    }

    /** Quotes a CSV cell and stops spreadsheet formula injection (cells starting with = + - @). */
    private static String csvCell(String value) {
        String text = value == null ? "" : value;
        if (!text.isEmpty() && "=+-@".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
