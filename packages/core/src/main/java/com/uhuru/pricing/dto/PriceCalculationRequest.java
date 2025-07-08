package com.uhuru.pricing.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Request DTO for price calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceCalculationRequest {

    @NotNull(message = "Item type is required")
    private PricingItemType itemType;

    @NotNull(message = "Item ID is required")
    @Positive(message = "Item ID must be positive")
    private Long itemId;

    // Quantity and capacity
    @Positive(message = "Quantity must be positive")
    @Builder.Default
    private Integer quantity = 1;

    @Positive(message = "Participants must be positive")
    private Integer participants;

    // Time-based parameters
    @DecimalMin(value = "0.1", message = "Duration must be at least 0.1 hours")
    private BigDecimal duration; // in hours

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    // Distance-based parameters (for vehicles)
    @DecimalMin(value = "0.0", message = "Distance cannot be negative")
    private BigDecimal distance; // in km or miles

    @Pattern(regexp = "KM|MILE", message = "Distance unit must be KM or MILE")
    @Builder.Default
    private String distanceUnit = "KM";

    // Location parameters
    private Long locationId;
    private Long pickupLocationId;
    private Long dropoffLocationId;

    // Customer parameters
    private Long customerId;
    private String customerType;
    private String loyaltyTier;

    // Pricing options
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    private String currency;

    @Builder.Default
    private Boolean applyBusinessRules = true;

    @Builder.Default
    private Boolean includeDiscounts = true;

    @Builder.Default
    private Boolean includeTaxes = true;

    // Rule overrides
    private List<Long> excludeRules; // Rule IDs to exclude
    private List<Long> includeRules; // Rule IDs to force include

    @DecimalMin(value = "0.0", message = "Custom discount percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Custom discount percentage cannot exceed 100%")
    private BigDecimal customDiscountPercentage;

    // Additional parameters
    private Map<String, Object> additionalData;

    /**
     * Enum for pricing item types
     */
    public enum PricingItemType {
        STAFF,
        VEHICLE,
        PRODUCT,
        SERVICE,
        ACCOMMODATION,
        EQUIPMENT
    }

    /**
     * Check if this is a time-based pricing request
     * @return true if duration is specified
     */
    public boolean isTimeBased() {
        return duration != null && duration.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if this is a distance-based pricing request
     * @return true if distance is specified
     */
    public boolean isDistanceBased() {
        return distance != null && distance.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if this is a multi-day request
     * @return true if start and end dates are different
     */
    public boolean isMultiDay() {
        return startDate != null && endDate != null && !startDate.equals(endDate);
    }

    /**
     * Get the effective quantity (participants or quantity)
     * @return effective quantity for pricing calculations
     */
    public int getEffectiveQuantity() {
        if (participants != null && participants > 0) {
            return participants;
        }
        return quantity != null ? quantity : 1;
    }

    /**
     * Check if weekend pricing should apply
     * @return true if request is for weekend
     */
    public boolean isWeekend() {
        if (startDate == null) {
            return false;
        }
        int dayOfWeek = startDate.getDayOfWeek().getValue();
        return dayOfWeek == 6 || dayOfWeek == 7; // Saturday or Sunday
    }

    /**
     * Check if custom rules are specified
     * @return true if include or exclude rules are specified
     */
    public boolean hasCustomRules() {
        return (includeRules != null && !includeRules.isEmpty()) ||
               (excludeRules != null && !excludeRules.isEmpty());
    }

    /**
     * Get distance in kilometers (convert from miles if needed)
     * @return distance in kilometers
     */
    public BigDecimal getDistanceInKm() {
        if (distance == null) {
            return null;
        }
        
        if ("MILE".equals(distanceUnit)) {
            // Convert miles to kilometers (1 mile = 1.60934 km)
            return distance.multiply(new BigDecimal("1.60934"));
        }
        
        return distance;
    }

    /**
     * Get total duration in hours (calculate from dates if not specified)
     * @return duration in hours
     */
    public BigDecimal getTotalDuration() {
        if (duration != null) {
            return duration;
        }
        
        if (startDate != null && endDate != null) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            if (days == 0) {
                days = 1; // Same day booking counts as 1 day
            }
            return BigDecimal.valueOf(days * 24); // Convert days to hours
        }
        
        // Default to 1 hour if no duration specified
        return new BigDecimal("1.0");
    }

    /**
     * Validate the request for consistency
     * @throws IllegalArgumentException if validation fails
     */
    public void validate() {
        if (endDate != null && startDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        
        if (endTime != null && startTime != null && startDate != null && endDate != null &&
            startDate.equals(endDate) && endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("End time cannot be before start time on the same day");
        }
        
        if (participants != null && quantity != null && participants > quantity) {
            throw new IllegalArgumentException("Participants cannot exceed quantity");
        }
        
        if (customDiscountPercentage != null && !includeDiscounts) {
            throw new IllegalArgumentException("Cannot apply custom discount when discounts are disabled");
        }
    }
}