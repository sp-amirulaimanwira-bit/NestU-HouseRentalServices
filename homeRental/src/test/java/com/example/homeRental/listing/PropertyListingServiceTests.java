package com.example.homeRental.listing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class PropertyListingServiceTests {

    @Autowired
    private PropertyListingService service;

    @Autowired
    private PropertyListingRepository repository;

    @Test
    void ownerQueriesAndMutationsCannotAccessAnotherOwnersListing() {
        service.create("owner-a", form("Campus studio", null), List.of());
        var listing = service.findOwnListings("owner-a").get(0);

        assertThat(service.findOwnListings("owner-b")).isEmpty();
        assertThatThrownBy(() -> service.changeActiveState(
                "owner-b", listing.getId(), listing.getVersion(), false))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.PENDING);
    }

    @Test
    void availabilityChangesPreserveApprovalAndDetailEditsRequireReview() {
        service.create("owner-a", form("Campus studio", null), List.of());
        var listing = service.findOwnListings("owner-a").get(0);
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.PENDING);

        listing.approve();
        repository.flush();
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.APPROVED);

        service.updateAvailability("owner-a", listing.getId(),
                new AvailabilityForm(0, listing.getAvailableFrom(), listing.getVersion()));
        repository.flush();
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.FULLY_BOOKED);

        service.updateAvailability("owner-a", listing.getId(),
                new AvailabilityForm(1, listing.getAvailableFrom(), listing.getVersion()));
        repository.flush();
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.APPROVED);

        service.edit("owner-a", listing.getId(), form("Renovated campus studio", listing.getVersion()),
                List.of(), false);
        assertThat(listing.getStatus()).isEqualTo(ListingStatus.PENDING);
    }

    private ListingForm form(String title, Long version) {
        return new ListingForm(title, "12 Jalan Pendidikan", "Studio near campus", new BigDecimal("2.50"),
                new BigDecimal("680.00"), new BigDecimal("400.00"), RoomType.STUDIO, "Wi-Fi",
                "", "+60 123456789", 1, LocalDate.of(2027, 1, 1), version);
    }
}
