package com.example.homeRental.listing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(name = "property_listings", uniqueConstraints = @UniqueConstraint(
        name = "uk_listing_owner_title_address", columnNames = {"owner_key", "title_key", "address_key"}))
public class PropertyListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "owner_key", nullable = false, updatable = false)
    private String ownerKey;

    @Column(name = "title_key", nullable = false, length = 240)
    private String titleKey;

    @Column(name = "address_key", nullable = false, length = 500)
    private String addressKey;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 250)
    private String address;

    @Column(nullable = false, length = 3000)
    private String description;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal distanceKm;

    @Column(nullable = false, precision = 9, scale = 2)
    private BigDecimal monthlyRent;

    @Column(nullable = false, precision = 9, scale = 2)
    private BigDecimal deposit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private RoomType roomType;

    @Column(length = 500)
    private String facilities;

    @Column(length = 120)
    private String tenantPreference;

    @Column(nullable = false, length = 25)
    private String contactPhone;

    @Column(nullable = false)
    private int unitsAvailable;

    @Column(nullable = false)
    private LocalDate availableFrom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private ListingStatus status = ListingStatus.PENDING;

    @ElementCollection
    @CollectionTable(name = "property_listing_photos", joinColumns = @JoinColumn(name = "listing_id"))
    @OrderColumn(name = "photo_position")
    private List<ListingPhoto> photos = new ArrayList<>();

    protected PropertyListing() {
    }

    PropertyListing(String ownerKey, ListingForm form) {
        this.ownerKey = ownerKey;
        apply(form);
    }

    static String normalize(String value) {
        return value.replaceAll("(?U)\\s+", " ").strip().toLowerCase(Locale.ROOT);
    }

    void apply(ListingForm form) {
        title = form.title().strip();
        titleKey = normalize(title);
        address = form.address().strip();
        addressKey = normalize(address);
        description = form.description().strip();
        distanceKm = form.distanceKm();
        monthlyRent = form.monthlyRent();
        deposit = form.deposit();
        roomType = form.roomType();
        facilities = form.facilities() == null ? "" : form.facilities().strip();
        tenantPreference = form.tenantPreference() == null ? "" : form.tenantPreference().strip();
        contactPhone = form.contactPhone().strip();
        setAvailability(form.unitsAvailable(), form.availableFrom());
        if (status != ListingStatus.INACTIVE) {
            status = ListingStatus.PENDING;
        }
    }

    public void setAvailability(int units, LocalDate from) {
        if (units < 0 || units > 999 || from == null) {
            throw new IllegalArgumentException("Enter an availability date and 0 to 999 units.");
        }
        unitsAvailable = units;
        availableFrom = from;
        if (status == ListingStatus.APPROVED || status == ListingStatus.FULLY_BOOKED) {
            status = units == 0 ? ListingStatus.FULLY_BOOKED : ListingStatus.APPROVED;
        }
    }

    public void deactivate() {
        status = ListingStatus.INACTIVE;
    }

    void reactivate() {
        status = ListingStatus.PENDING;
    }

    // Module 4 can call these methods after its administrator authorization check.
    public void approve() {
        requirePending();
        status = unitsAvailable == 0 ? ListingStatus.FULLY_BOOKED : ListingStatus.APPROVED;
    }

    public void reject() {
        requirePending();
        status = ListingStatus.REJECTED;
    }

    private void requirePending() {
        if (status != ListingStatus.PENDING) {
            throw new IllegalStateException("Only pending listings can be reviewed.");
        }
    }

    void replacePhotos(List<ListingPhoto> replacements) {
        photos.clear();
        photos.addAll(replacements);
    }

    ListingPhoto photoAt(int position) {
        return photos.get(position);
    }

    ListingForm toForm() {
        return new ListingForm(title, address, description, distanceKm, monthlyRent, deposit,
                roomType, facilities, tenantPreference, contactPhone, unitsAvailable, availableFrom, version);
    }

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public String getOwnerKey() { return ownerKey; }
    public String getTitle() { return title; }
    public String getAddress() { return address; }
    public String getDescription() { return description; }
    public BigDecimal getDistanceKm() { return distanceKm; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public BigDecimal getDeposit() { return deposit; }
    public RoomType getRoomType() { return roomType; }
    public String getFacilities() { return facilities; }
    public String getTenantPreference() { return tenantPreference; }
    public String getContactPhone() { return contactPhone; }
    public int getUnitsAvailable() { return unitsAvailable; }
    public LocalDate getAvailableFrom() { return availableFrom; }
    public ListingStatus getStatus() { return status; }
    public int getPhotoCount() { return photos.size(); }

    public String getStatusLabel() {
        return switch (status) {
            case PENDING -> "Pending review";
            case APPROVED -> "Approved";
            case REJECTED -> "Rejected";
            case INACTIVE -> "Inactive";
            case FULLY_BOOKED -> "Fully booked";
        };
    }
}
