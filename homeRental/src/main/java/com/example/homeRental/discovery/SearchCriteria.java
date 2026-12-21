package com.example.homeRental.discovery;

import java.math.BigDecimal;
import java.util.Set;

import com.example.homeRental.listing.RoomType;

/** The filters a student chose. Null / empty means "do not filter on this". */
record SearchCriteria(
        String keyword,
        String area,
        RoomType roomType,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal maxDistance,
        Set<String> facilities,
        String tenantPreference,
        boolean availableOnly,
        SortOption sort) {
}
