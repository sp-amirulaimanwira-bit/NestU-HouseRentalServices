package com.example.homeRental.discovery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Pattern;

import com.example.homeRental.listing.ListingStatus;
import com.example.homeRental.listing.PropertyListing;
import com.example.homeRental.listing.PropertyListingRepository;
import com.example.homeRental.listing.PublicListingPhotos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only search over listings that the owner module has published.
 * Only APPROVED and FULLY_BOOKED listings are ever visible here. PENDING, REJECTED and INACTIVE never are.
 * Filtering happens in memory, which is fine for a student-project data size and keeps this module
 * independent of the owner module's repository (no changes to their files).
 */
@Service
@Transactional(readOnly = true)
class DiscoveryService {

    /** Areas offered in the dropdown. A listing matches an area when its address or title mentions it. */
    static final List<String> AREAS = List.of(
            "Pulai Heights", "Taman Desa Skudai", "Taman Pulai Utama", "Taman Sri Skudai", "Taman Universiti");

    static final List<String> DISTANCE_OPTIONS = List.of("2", "5", "10");

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    /** Facility name shown to the student -> words that count as a match inside the owner's free-text facilities. */
    private static final Map<String, List<Pattern>> FACILITY_FILTERS = facilityFilters();

    private final PropertyListingRepository listings;

    DiscoveryService(PropertyListingRepository listings) {
        this.listings = listings;
    }

    // ------------------------------------------------------------------ home + search

    /** Newest available listings for the home page. */
    List<ListingCard> latest(int limit) {
        LocalDate today = LocalDate.now();
        return listings.findByStatusOrderByIdDesc(ListingStatus.APPROVED).stream()
                .limit(limit)
                .map(listing -> toCard(listing, today))
                .toList();
    }

    List<ListingCard> search(SearchCriteria c) {
        LocalDate today = LocalDate.now();
        return publicListings().stream()
                .filter(l -> matchesKeyword(l, c.keyword()))
                .filter(l -> matchesArea(l, c.area()))
                .filter(l -> c.roomType() == null || l.getRoomType() == c.roomType())
                .filter(l -> c.minPrice() == null || l.getMonthlyRent().compareTo(c.minPrice()) >= 0)
                .filter(l -> c.maxPrice() == null || l.getMonthlyRent().compareTo(c.maxPrice()) <= 0)
                .filter(l -> c.maxDistance() == null || l.getDistanceKm().compareTo(c.maxDistance()) <= 0)
                .filter(l -> c.facilities().stream().allMatch(f -> hasFacility(l.getFacilities(), f)))
                .filter(l -> matchesTenant(l, c.tenantPreference()))
                .filter(l -> !c.availableOnly() || isAvailableNow(l, today))
                .sorted(comparator(c.sort()))
                .map(l -> toCard(l, today))
                .toList();
    }

    /** Tenant preferences that really exist on published listings, so the dropdown never offers dead choices. */
    List<String> tenantPreferenceOptions() {
        Map<String, String> unique = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (PropertyListing l : publicListings()) {
            String value = l.getTenantPreference();
            if (value != null && !value.isBlank()) {
                unique.putIfAbsent(value.strip(), value.strip());
            }
        }
        return new ArrayList<>(unique.values());
    }

    static List<String> facilityOptions() {
        return List.copyOf(FACILITY_FILTERS.keySet());
    }

    static boolean isKnownFacility(String name) {
        return FACILITY_FILTERS.containsKey(name);
    }

    // ------------------------------------------------------------------ detail + photos

    Optional<ListingDetails> details(long id) {
        return findPublic(id).map(l -> toDetails(l, LocalDate.now()));
    }

    Optional<PublicListingPhotos.Photo> photo(long id, int index) {
        return findPublic(id).flatMap(l -> PublicListingPhotos.find(l, index));
    }

    // ------------------------------------------------------------------ internals

    private List<PropertyListing> publicListings() {
        List<PropertyListing> all = new ArrayList<>(listings.findByStatusOrderByIdDesc(ListingStatus.APPROVED));
        all.addAll(listings.findByStatusOrderByIdDesc(ListingStatus.FULLY_BOOKED));
        return all;
    }

    private Optional<PropertyListing> findPublic(long id) {
        return listings.findByIdAndStatus(id, ListingStatus.APPROVED)
                .or(() -> listings.findByIdAndStatus(id, ListingStatus.FULLY_BOOKED));
    }

    private static Comparator<PropertyListing> comparator(SortOption sort) {
        Comparator<PropertyListing> newest = Comparator.comparing(PropertyListing::getId).reversed();
        return switch (sort) {
            case PRICE_LOW -> Comparator.comparing(PropertyListing::getMonthlyRent).thenComparing(newest);
            case PRICE_HIGH -> Comparator.comparing(PropertyListing::getMonthlyRent).reversed().thenComparing(newest);
            case DISTANCE -> Comparator.comparing(PropertyListing::getDistanceKm).thenComparing(newest);
            case NEWEST -> newest;
        };
    }

    /** Every word the student typed must appear somewhere in the listing text. */
    private static boolean matchesKeyword(PropertyListing l, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String haystack = String.join(" ", l.getTitle(), l.getAddress(), l.getDescription(),
                nullToEmpty(l.getFacilities()), l.getRoomType().getLabel()).toLowerCase(Locale.ROOT);
        for (String word : keyword.strip().toLowerCase(Locale.ROOT).split("\\s+")) {
            if (!haystack.contains(word)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesArea(PropertyListing l, String area) {
        if (area == null || area.isBlank()) {
            return true;
        }
        String text = (l.getAddress() + " " + l.getTitle()).toLowerCase(Locale.ROOT);
        return text.contains(area.strip().toLowerCase(Locale.ROOT));
    }

    private static boolean matchesTenant(PropertyListing l, String tenant) {
        if (tenant == null || tenant.isBlank()) {
            return true;
        }
        return l.getTenantPreference() != null && l.getTenantPreference().strip().equalsIgnoreCase(tenant.strip());
    }

    private static boolean hasFacility(String facilitiesText, String facility) {
        List<Pattern> patterns = FACILITY_FILTERS.get(facility);
        if (patterns == null) {
            return true;   // unknown name: ignore it instead of hiding everything
        }
        String text = nullToEmpty(facilitiesText);
        return patterns.stream().anyMatch(p -> p.matcher(text).find());
    }

    /** Available = approved, has units, and the move-in date has already arrived. */
    private static boolean isAvailableNow(PropertyListing l, LocalDate today) {
        return l.getStatus() == ListingStatus.APPROVED && !l.getAvailableFrom().isAfter(today);
    }

    private record Availability(String label, String tone) {
    }

    private static Availability availability(PropertyListing l, LocalDate today) {
        if (l.getStatus() == ListingStatus.FULLY_BOOKED) {
            return new Availability("Fully booked", "off");
        }
        if (l.getAvailableFrom().isAfter(today)) {
            return new Availability("Available from " + l.getAvailableFrom().format(DATE), "soon");
        }
        return new Availability("Available", "ok");
    }

    private static ListingCard toCard(PropertyListing l, LocalDate today) {
        Availability a = availability(l, today);
        return new ListingCard(l.getId(), l.getTitle(), l.getAddress(), money(l.getMonthlyRent()),
                km(l.getDistanceKm()), l.getRoomType().getLabel(), a.label(), a.tone());
    }

    private static ListingDetails toDetails(PropertyListing l, LocalDate today) {
        Availability a = availability(l, today);
        List<String> facilities = Arrays.stream(nullToEmpty(l.getFacilities()).split("[,;\\n]"))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
        return new ListingDetails(l.getId(), l.getTitle(), l.getAddress(), l.getDescription(),
                money(l.getMonthlyRent()), money(l.getDeposit()), km(l.getDistanceKm()),
                l.getRoomType().getLabel(), facilities, nullToEmpty(l.getTenantPreference()),
                a.label(), a.tone(), l.getUnitsAvailable(), l.getAvailableFrom().format(DATE),
                l.getPhotoCount());
    }

    private static String money(BigDecimal value) {
        boolean whole = value.stripTrailingZeros().scale() <= 0;
        return String.format(Locale.ENGLISH, whole ? "RM %,.0f" : "RM %,.2f", value);
    }

    private static String km(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static Map<String, List<Pattern>> facilityFilters() {
        Map<String, List<Pattern>> map = new LinkedHashMap<>();
        map.put("WiFi", patterns("wifi", "wi-fi", "internet"));
        map.put("Air-con", patterns("air-con", "aircon", "aircond", "air cond", "air-conditioning",
                "air conditioning", "air conditioner"));
        map.put("Washing machine", patterns("washing machine", "washer"));
        map.put("Fridge", patterns("fridge", "refrigerator"));
        map.put("Kitchen", patterns("kitchen"));
        map.put("Parking", patterns("parking"));
        map.put("Furnished", patterns("furnished"));
        return Collections.unmodifiableMap(map);
    }

    /** Whole-word match, so "furnished" does NOT match "unfurnished". */
    private static List<Pattern> patterns(String... words) {
        return Arrays.stream(words)
                .map(w -> Pattern.compile("(?<!\\p{L})" + Pattern.quote(w) + "(?!\\p{L})",
                        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE))
                .toList();
    }
}
