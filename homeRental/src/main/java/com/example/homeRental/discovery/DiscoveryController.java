package com.example.homeRental.discovery;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.example.homeRental.listing.RoomType;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * Public pages: home page, search + filter, listing details and listing photos.
 * No login is needed to browse. Saving favourites, reporting and "Request to Rent" belong to other modules.
 */
@Controller
class DiscoveryController {

    private static final BigDecimal MAX_NUMBER = new BigDecimal("1000000");
    private static final int HOME_LATEST = 6;

    private final DiscoveryService service;

    DiscoveryController(DiscoveryService service) {
        this.service = service;
    }

    @GetMapping({"/", "/dashboard"})
    String home(Model model) {
        model.addAttribute("latest", service.latest(HOME_LATEST));
        model.addAttribute("areas", DiscoveryService.AREAS);
        model.addAttribute("roomTypes", RoomType.values());
        return "discovery/home";
    }

    /** Every parameter is optional and read as plain text, so a bad value is ignored instead of causing an error page. */
    @GetMapping("/listings")
    String search(@RequestParam(required = false) String q,
                  @RequestParam(required = false) String area,
                  @RequestParam(required = false) String roomType,
                  @RequestParam(required = false) String minPrice,
                  @RequestParam(required = false) String maxPrice,
                  @RequestParam(required = false) String maxDistance,
                  @RequestParam(name = "facility", required = false) List<String> facility,
                  @RequestParam(required = false) String tenant,
                  @RequestParam(required = false) String available,
                  @RequestParam(required = false) String sort,
                  Model model) {

        String keyword = clean(q, 100);
        String areaValue = area != null && DiscoveryService.AREAS.contains(area) ? area : "";
        RoomType type = parseRoomType(roomType);
        BigDecimal min = parseNumber(minPrice);
        BigDecimal max = parseNumber(maxPrice);
        BigDecimal distance = parseNumber(maxDistance);
        Set<String> facilities = knownFacilities(facility);
        String tenantValue = clean(tenant, 120);
        boolean availableOnly = "true".equals(available);
        SortOption sortOption = SortOption.fromKey(sort);

        var criteria = new SearchCriteria(keyword, areaValue, type, min, max, distance,
                facilities, tenantValue, availableOnly, sortOption);
        model.addAttribute("cards", service.search(criteria));

        // Echo the cleaned values back so the form keeps what the student chose.
        model.addAttribute("q", keyword);
        model.addAttribute("area", areaValue);
        model.addAttribute("roomType", type == null ? "" : type.name());
        model.addAttribute("minPrice", text(min));
        model.addAttribute("maxPrice", text(max));
        model.addAttribute("maxDistance", text(distance));
        model.addAttribute("selectedFacilities", facilities);
        model.addAttribute("tenant", tenantValue);
        model.addAttribute("available", availableOnly);
        model.addAttribute("sort", sortOption.getKey());

        // Choices for the form.
        model.addAttribute("areas", DiscoveryService.AREAS);
        model.addAttribute("roomTypes", RoomType.values());
        model.addAttribute("distanceOptions", DiscoveryService.DISTANCE_OPTIONS);
        model.addAttribute("facilityOptions", DiscoveryService.facilityOptions());
        model.addAttribute("tenantOptions", service.tenantPreferenceOptions());
        model.addAttribute("sortOptions", SortOption.values());
        return "discovery/search";
    }

    @GetMapping("/listings/{id}")
    String details(@PathVariable long id, Model model) {
        ListingDetails details = service.details(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("listing", details);
        return "discovery/details";
    }

    /** Public photo of a published listing. Owner-only photo URLs stay in the owner module. */
    @GetMapping("/listings/{id}/photos/{index}")
    ResponseEntity<byte[]> photo(@PathVariable long id, @PathVariable int index) {
        var photo = service.photo(id, index)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .body(photo.data());
    }

    // ------------------------------------------------------------------ small helpers

    private static String clean(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String stripped = value.strip();
        return stripped.length() > maxLength ? stripped.substring(0, maxLength) : stripped;
    }

    private static RoomType parseRoomType(String value) {
        try {
            return value == null || value.isBlank() ? null : RoomType.valueOf(value.strip());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** Valid, non-negative and not absurdly large. Anything else is treated as "not filled in". */
    private static BigDecimal parseNumber(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            BigDecimal number = new BigDecimal(value.strip());
            return number.signum() < 0 || number.compareTo(MAX_NUMBER) > 0 ? null : number;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String text(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private static Set<String> knownFacilities(List<String> chosen) {
        Set<String> result = new LinkedHashSet<>();
        if (chosen != null) {
            for (String name : chosen) {
                if (DiscoveryService.isKnownFacility(name)) {
                    result.add(name);
                }
            }
        }
        return result;
    }
}
