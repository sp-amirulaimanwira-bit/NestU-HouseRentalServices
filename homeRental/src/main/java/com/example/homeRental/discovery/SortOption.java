package com.example.homeRental.discovery;

/** Sort choices shown in the "Sort by" dropdown. Public so Thymeleaf can read getKey()/getLabel(). */
public enum SortOption {
    NEWEST("newest", "Newest first"),
    PRICE_LOW("price_asc", "Price: low to high"),
    PRICE_HIGH("price_desc", "Price: high to low"),
    DISTANCE("distance", "Distance: nearest first");

    private final String key;
    private final String label;

    SortOption(String key, String label) {
        this.key = key;
        this.label = label;
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    /** Unknown or missing values fall back to NEWEST, so a forged URL never breaks the page. */
    static SortOption fromKey(String key) {
        for (SortOption option : values()) {
            if (option.key.equals(key)) {
                return option;
            }
        }
        return NEWEST;
    }
}
