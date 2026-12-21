package com.example.homeRental.listing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.DirectFieldAccessor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * TEST DATA ONLY. Runs only with the "search-demo" profile.
 * There is no admin approval screen yet (Module 4), so a newly added listing stays PENDING and is
 * (correctly) hidden from search. This class inserts ready-made listings in every status so the
 * search page, filters, sorting and the "hidden statuses" rule can be tried. Delete it once Module 4 exists.
 * All names, addresses, prices and phone numbers are fake.
 */
@Configuration
@Profile("search-demo")
class SearchDemoData {

    private static final String OWNER = "sample-owner";

    @Bean
    CommandLineRunner seedSampleListings(PropertyListingRepository repository) {
        return args -> {
            if (!repository.findByOwnerKeyOrderByIdDesc(OWNER).isEmpty()) {
                return;   // already seeded
            }
            LocalDate today = LocalDate.now();
            repository.saveAll(List.of(
                sample("Private room near campus gate", "12 Jalan Pendidikan, Taman Universiti, Skudai",
                        "Quiet private room, five minutes from the campus gate.",
                        "1.2", "450", RoomType.PRIVATE_ROOM,
                        "WiFi, Air-con, Washing machine, Furnished", "Students only", 3, today, ListingStatus.APPROVED),
                sample("Shared room, two sharing", "8 Jalan Pendidikan, Taman Universiti, Skudai",
                        "Budget shared room for two students.",
                        "1.8", "250", RoomType.SHARED_ROOM,
                        "WiFi, Fan", "Male students only", 2, today, ListingStatus.APPROVED),
                sample("Studio with kitchenette", "55 Jalan Desa 3, Taman Desa Skudai",
                        "Self-contained studio with its own kitchenette.",
                        "3.2", "900", RoomType.STUDIO,
                        "WiFi, Air-con, Fridge, Kitchen, Furnished", "", 1, today, ListingStatus.APPROVED),
                sample("Terrace house for a group", "21 Jalan Desa 5, Taman Desa Skudai",
                        "Whole terrace house, suitable for a group of students.",
                        "3.5", "1300", RoomType.ENTIRE_UNIT,
                        "WiFi, Air-con, Fridge, Washing machine, Kitchen, Parking", "Students only", 1, today, ListingStatus.APPROVED),
                sample("Private room, female only", "3 Jalan Sri 2, Taman Sri Skudai",
                        "Private room in a female-only house.",
                        "4.5", "400", RoomType.PRIVATE_ROOM,
                        "WiFi, Fan, Parking", "Female students only", 1, today, ListingStatus.APPROVED),
                sample("Apartment with pool", "Block B, Pulai Heights, Skudai",
                        "Apartment with parking and pool, available next month.",
                        "6", "1100", RoomType.ENTIRE_UNIT,
                        "WiFi, Air-con, Parking, Kitchen, Furnished", "", 1, today.plusDays(30), ListingStatus.APPROVED),
                sample("Shared room (fully booked)", "17 Jalan Utama 1, Taman Pulai Utama",
                        "Shared room, currently full.",
                        "7.5", "280", RoomType.SHARED_ROOM,
                        "WiFi, Washing machine", "Students only", 0, today, ListingStatus.FULLY_BOOKED),
                sample("Private room with own bathroom", "19 Jalan Utama 2, Taman Pulai Utama",
                        "Private room with attached bathroom.",
                        "7.8", "500", RoomType.PRIVATE_ROOM,
                        "WiFi, Air-con, Unfurnished", "Students only", 2, today, ListingStatus.APPROVED),
                // These three must NEVER show up on the public pages:
                sample("HIDDEN test: pending review", "1 Jalan Ujian, Taman Universiti, Skudai",
                        "Pending listings must not be public.",
                        "1", "300", RoomType.PRIVATE_ROOM, "WiFi", "", 1, today, ListingStatus.PENDING),
                sample("HIDDEN test: rejected", "2 Jalan Ujian, Taman Universiti, Skudai",
                        "Rejected listings must not be public.",
                        "1", "300", RoomType.PRIVATE_ROOM, "WiFi", "", 1, today, ListingStatus.REJECTED),
                sample("HIDDEN test: inactive", "3 Jalan Ujian, Taman Universiti, Skudai",
                        "Inactive listings must not be public.",
                        "1", "300", RoomType.PRIVATE_ROOM, "WiFi", "", 1, today, ListingStatus.INACTIVE)
            ));
        };
    }

    /** Fields are set directly because the entity has no public setters (only the owner form fills it in). */
    private static PropertyListing sample(String title, String address, String description, String km,
                                          String rent, RoomType roomType, String facilities, String tenant,
                                          int units, LocalDate availableFrom, ListingStatus status) {
        PropertyListing listing = new PropertyListing();
        DirectFieldAccessor fields = new DirectFieldAccessor(listing);
        fields.setPropertyValue("ownerKey", OWNER);
        fields.setPropertyValue("title", title);
        fields.setPropertyValue("titleKey", PropertyListing.normalize(title));
        fields.setPropertyValue("address", address);
        fields.setPropertyValue("addressKey", PropertyListing.normalize(address));
        fields.setPropertyValue("description", description);
        fields.setPropertyValue("distanceKm", new BigDecimal(km));
        fields.setPropertyValue("monthlyRent", new BigDecimal(rent));
        fields.setPropertyValue("deposit", new BigDecimal(rent));
        fields.setPropertyValue("roomType", roomType);
        fields.setPropertyValue("facilities", facilities);
        fields.setPropertyValue("tenantPreference", tenant);
        fields.setPropertyValue("contactPhone", "0123456789");
        fields.setPropertyValue("unitsAvailable", units);
        fields.setPropertyValue("availableFrom", availableFrom);
        fields.setPropertyValue("status", status);
        return listing;
    }
}
