package com.example.homeRental.listing;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Lob;

@Embeddable
class ListingPhoto {

    @Column(nullable = false, length = 30)
    private String contentType;

    @Lob
    @Column(nullable = false)
    private byte[] data;

    protected ListingPhoto() {
    }

    ListingPhoto(String contentType, byte[] data) {
        this.contentType = contentType;
        this.data = data;
    }

    String contentType() {
        return contentType;
    }

    byte[] data() {
        return data;
    }
}
