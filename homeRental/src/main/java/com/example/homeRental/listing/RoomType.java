package com.example.homeRental.listing;

public enum RoomType {
    PRIVATE_ROOM("Private room"),
    SHARED_ROOM("Shared room"),
    STUDIO("Studio"),
    ENTIRE_UNIT("Entire unit");

    private final String label;

    RoomType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
