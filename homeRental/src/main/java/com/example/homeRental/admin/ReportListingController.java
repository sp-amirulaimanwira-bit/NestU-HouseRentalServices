package com.example.homeRental.admin;

import com.example.homeRental.listing.ListingStatus;
import com.example.homeRental.listing.PropertyListingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

/**
 * Students report a listing from the listing details page ("Report this listing").
 * The report goes into the administrator's moderation queue (Module 4). Needs ROLE_STUDENT.
 */
@Controller
class ReportListingController {

    private final AdminService service;
    private final PropertyListingRepository listings;

    ReportListingController(AdminService service, PropertyListingRepository listings) {
        this.service = service;
        this.listings = listings;
    }

    @GetMapping("/listings/{id}/report")
    String form(@PathVariable Long id, Model model) {
        model.addAttribute("listing", reportable(id));
        model.addAttribute("reasons", ReportReason.values());
        return "moderation/report-form";
    }

    @PostMapping("/listings/{id}/report")
    String submit(@PathVariable Long id, @RequestParam(required = false) ReportReason reason,
                  @RequestParam(defaultValue = "") String details, Principal student, Model model) {
        try {
            service.submitReport(student.getName(), id, reason, details);
            model.addAttribute("listing", reportable(id));
            return "moderation/report-done";
        } catch (AdminRuleException e) {
            model.addAttribute("listing", reportable(id));
            model.addAttribute("reasons", ReportReason.values());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("reason", reason);
            model.addAttribute("details", details);
            return "moderation/report-form";
        }
    }

    private com.example.homeRental.listing.PropertyListing reportable(Long id) {
        return listings.findById(id)
                .filter(l -> l.getStatus() == ListingStatus.APPROVED || l.getStatus() == ListingStatus.FULLY_BOOKED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found."));
    }
}
