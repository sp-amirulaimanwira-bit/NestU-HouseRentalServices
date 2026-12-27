package com.example.homeRental.admin;

import com.example.homeRental.listing.PropertyListing;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A student's report about a listing. Many reports can point at one listing. */
@Entity
@Table(name = "listing_reports")
public class ListingReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private PropertyListing listing;

    @Column(nullable = false, length = 100)
    private String reporterKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReportReason reason;

    @Column(length = 1000)
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.OPEN;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(length = 100)
    private String resolvedBy;

    @Column(length = 500)
    private String resolutionNote;

    private LocalDateTime resolvedAt;

    protected ListingReport() {
    }

    public ListingReport(PropertyListing listing, String reporterKey, ReportReason reason, String details) {
        this.listing = listing;
        this.reporterKey = reporterKey;
        this.reason = reason;
        this.details = details;
        this.createdAt = LocalDateTime.now();
    }

    void close(ReportStatus outcome, String adminKey, String note) {
        if (status != ReportStatus.OPEN) {
            throw new IllegalStateException("This report has already been handled.");
        }
        status = outcome;
        resolvedBy = adminKey;
        resolutionNote = note;
        resolvedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public PropertyListing getListing() { return listing; }
    public String getReporterKey() { return reporterKey; }
    public ReportReason getReason() { return reason; }
    public String getDetails() { return details; }
    public ReportStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getResolvedBy() { return resolvedBy; }
    public String getResolutionNote() { return resolutionNote; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
}
