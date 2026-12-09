package com.example.homeRental.listing;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public record AvailabilityForm(
        @NotNull(message = "Enter the number of available units.")
        @Min(value = 0, message = "Units must be zero or greater.")
        @Max(value = 999, message = "Enter no more than 999 units.") Integer unitsAvailable,
        @NotNull(message = "Choose an available-from date.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableFrom,
        @NotNull Long version) {
}
