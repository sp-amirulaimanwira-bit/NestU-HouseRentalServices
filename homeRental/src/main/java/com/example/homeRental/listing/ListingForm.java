package com.example.homeRental.listing;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

public record ListingForm(
        @NotBlank(message = "Enter a listing title.")
        @Size(max = 120, message = "Use 120 characters or fewer for the title.") String title,
        @NotBlank(message = "Enter the property address.")
        @Size(max = 250, message = "Use 250 characters or fewer for the address.") String address,
        @NotBlank(message = "Enter a property description.")
        @Size(max = 3000, message = "Use 3,000 characters or fewer for the description.") String description,
        @NotNull(message = "Enter the distance to campus.")
        @DecimalMin(value = "0", message = "Distance must be zero or greater.")
        @Digits(integer = 4, fraction = 2, message = "Enter a distance up to 9999.99 km.") BigDecimal distanceKm,
        @NotNull(message = "Enter the monthly rent.")
        @DecimalMin(value = "0.01", message = "Monthly rent must be greater than zero.")
        @Digits(integer = 7, fraction = 2, message = "Enter rent in RM with up to two decimal places.")
        BigDecimal monthlyRent,
        @NotNull(message = "Enter the deposit or use 0 if none is required.")
        @DecimalMin(value = "0", message = "Deposit must be zero or greater.")
        @Digits(integer = 7, fraction = 2, message = "Enter the deposit in RM with up to two decimal places.")
        BigDecimal deposit,
        @NotNull(message = "Choose a room type.") RoomType roomType,
        @Size(max = 500, message = "Use 500 characters or fewer for facilities.") String facilities,
        @Size(max = 120, message = "Use 120 characters or fewer for tenant preference.") String tenantPreference,
        @NotBlank(message = "Enter the owner contact number.")
        @Pattern(regexp = "(?=(?:[^0-9]*[0-9]){7})[+0-9 ()-]{7,25}",
                message = "Enter a valid contact phone number.") String contactPhone,
        @NotNull(message = "Enter the number of available units.")
        @Min(value = 0, message = "Units must be zero or greater.")
        @Max(value = 999, message = "Enter no more than 999 units.") Integer unitsAvailable,
        @NotNull(message = "Choose an available-from date.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableFrom,
        Long version) {

    static ListingForm blank() {
        return new ListingForm("", "", "", null, null, null, null,
                "", "", "", 1, null, null);
    }
}
