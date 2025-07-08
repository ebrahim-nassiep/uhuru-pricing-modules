package com.uhuru.pricing.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Vehicle pricing configuration for transportation and equipment rental
 */
@Entity
@Table(name = "vehicle_pricing",
       indexes = {
           @Index(name = "idx_vehicle_pricing_vehicle", columnList = "vehicle_id"),
           @Index(name = "idx_vehicle_pricing_type", columnList = "vehicle_type"),
           @Index(name = "idx_vehicle_pricing_dates", columnList = "effective_date, end_date"),
           @Index(name = "idx_vehicle_pricing_active", columnList = "is_active"),
           @Index(name = "idx_vehicle_pricing_currency", columnList = "currency_code")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"id"})
public class VehiclePricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Vehicle Reference
    @Column(name = "vehicle_id")
    private Long vehicleId; // External reference to vehicle

    @Column(name = "vehicle_type", nullable = false, length = 50)
    @NotBlank(message = "Vehicle type is required")
    @Size(max = 50, message = "Vehicle type must not exceed 50 characters")
    private String vehicleType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private PricingCategory category;

    // Base Pricing
    @Column(name = "base_price", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Base price must be non-negative")
    private BigDecimal basePrice;

    // Time-based Rates
    @Column(name = "per_hour_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Per hour rate must be non-negative")
    private BigDecimal perHourRate;

    @Column(name = "daily_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Daily rate must be non-negative")
    private BigDecimal dailyRate;

    @Column(name = "weekly_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Weekly rate must be non-negative")
    private BigDecimal weeklyRate;

    @Column(name = "monthly_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Monthly rate must be non-negative")
    private BigDecimal monthlyRate;

    // Distance-based Rates
    @Column(name = "per_km_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Per km rate must be non-negative")
    private BigDecimal perKmRate;

    @Column(name = "per_mile_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Per mile rate must be non-negative")
    private BigDecimal perMileRate;

    // Additional Charges
    @Column(name = "fuel_surcharge", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal fuelSurcharge = BigDecimal.ZERO;

    @Column(name = "insurance_rate", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal insuranceRate = BigDecimal.ZERO;

    @Column(name = "cleaning_fee", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal cleaningFee = BigDecimal.ZERO;

    @Column(name = "delivery_fee", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    // Capacity and Limits
    @Column(name = "max_capacity")
    @Min(value = 1, message = "Maximum capacity must be at least 1")
    private Integer maxCapacity;

    @Column(name = "free_km_allowance", precision = 10, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Free km allowance must be non-negative")
    @Builder.Default
    private BigDecimal freeKmAllowance = BigDecimal.ZERO;

    @Column(name = "minimum_rental_hours", precision = 5, scale = 2)
    @DecimalMin(value = "0.5", message = "Minimum rental hours must be at least 0.5")
    @Builder.Default
    private BigDecimal minimumRentalHours = new BigDecimal("1.0");

    // Currency and Validity
    @Column(name = "currency_code", nullable = false, length = 3)
    @NotBlank(message = "Currency code is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Builder.Default
    private String currencyCode = "USD";

    @Column(name = "effective_date", nullable = false)
    @NotNull(message = "Effective date is required")
    private LocalDate effectiveDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Metadata
    @Enumerated(EnumType.STRING)
    @Column(name = "condition_type", length = 20)
    @Builder.Default
    private ConditionType conditionType = ConditionType.STANDARD;

    @Column(name = "requires_deposit")
    @Builder.Default
    private Boolean requiresDeposit = true;

    @Column(name = "deposit_amount", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Deposit amount must be non-negative")
    private BigDecimal depositAmount;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Audit Fields
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 1L;

    /**
     * Enum for vehicle condition types
     */
    public enum ConditionType {
        ECONOMY("Economy"),
        STANDARD("Standard"),
        PREMIUM("Premium"),
        LUXURY("Luxury");

        private final String displayName;

        ConditionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Pre-persist callback to set default values and validate dates
     */
    @PrePersist
    protected void onCreate() {
        if (effectiveDate == null) {
            effectiveDate = LocalDate.now();
        }
        if (currencyCode == null || currencyCode.trim().isEmpty()) {
            currencyCode = "USD";
        }
        if (isActive == null) {
            isActive = true;
        }
        if (conditionType == null) {
            conditionType = ConditionType.STANDARD;
        }
        if (requiresDeposit == null) {
            requiresDeposit = true;
        }
        if (fuelSurcharge == null) {
            fuelSurcharge = BigDecimal.ZERO;
        }
        if (insuranceRate == null) {
            insuranceRate = BigDecimal.ZERO;
        }
        if (cleaningFee == null) {
            cleaningFee = BigDecimal.ZERO;
        }
        if (deliveryFee == null) {
            deliveryFee = BigDecimal.ZERO;
        }
        if (freeKmAllowance == null) {
            freeKmAllowance = BigDecimal.ZERO;
        }
        if (minimumRentalHours == null) {
            minimumRentalHours = new BigDecimal("1.0");
        }
        validateDateRange();
    }

    /**
     * Pre-update callback to validate dates
     */
    @PreUpdate
    protected void onUpdate() {
        validateDateRange();
    }

    /**
     * Validate that effective date is before end date
     */
    private void validateDateRange() {
        if (endDate != null && effectiveDate != null && effectiveDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Effective date must be before end date");
        }
    }

    /**
     * Check if this pricing is currently active and within date range
     * @return true if pricing is active and current
     */
    public boolean isCurrentlyActive() {
        if (!Boolean.TRUE.equals(isActive)) {
            return false;
        }
        
        LocalDate today = LocalDate.now();
        if (effectiveDate != null && today.isBefore(effectiveDate)) {
            return false;
        }
        
        return endDate == null || !today.isAfter(endDate);
    }

    /**
     * Calculate time-based rental cost
     * @param hours number of rental hours
     * @return rental cost based on time
     */
    public BigDecimal calculateTimeCost(BigDecimal hours) {
        if (hours == null || hours.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Apply minimum rental hours
        BigDecimal effectiveHours = hours.max(minimumRentalHours != null ? minimumRentalHours : BigDecimal.ONE);

        // Choose the most appropriate rate
        BigDecimal daysRequested = effectiveHours.divide(new BigDecimal("24"), 2, BigDecimal.ROUND_UP);
        BigDecimal weeksRequested = effectiveHours.divide(new BigDecimal("168"), 2, BigDecimal.ROUND_UP); // 168 hours = 1 week

        // Use weekly rate if advantageous and available
        if (weeksRequested.compareTo(BigDecimal.ONE) >= 0 && weeklyRate != null) {
            BigDecimal weeklyTotal = weeklyRate.multiply(weeksRequested);
            BigDecimal dailyTotal = dailyRate != null ? dailyRate.multiply(daysRequested) : null;
            BigDecimal hourlyTotal = perHourRate != null ? perHourRate.multiply(effectiveHours) : null;
            
            return getBestRate(weeklyTotal, dailyTotal, hourlyTotal);
        }
        // Use daily rate if advantageous and available
        else if (daysRequested.compareTo(BigDecimal.ONE) >= 0 && dailyRate != null) {
            BigDecimal dailyTotal = dailyRate.multiply(daysRequested);
            BigDecimal hourlyTotal = perHourRate != null ? perHourRate.multiply(effectiveHours) : null;
            
            return getBestRate(dailyTotal, hourlyTotal, null);
        }
        // Use hourly rate
        else if (perHourRate != null) {
            return perHourRate.multiply(effectiveHours);
        }
        // Fallback to base price
        else if (basePrice != null) {
            return basePrice;
        }

        return BigDecimal.ZERO;
    }

    /**
     * Calculate distance-based cost
     * @param distanceKm distance in kilometers
     * @return distance-based cost
     */
    public BigDecimal calculateDistanceCost(BigDecimal distanceKm) {
        if (distanceKm == null || distanceKm.compareTo(BigDecimal.ZERO) <= 0 || perKmRate == null) {
            return BigDecimal.ZERO;
        }

        // Apply free kilometer allowance
        BigDecimal chargeableDistance = distanceKm.subtract(freeKmAllowance != null ? freeKmAllowance : BigDecimal.ZERO);
        
        if (chargeableDistance.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        return perKmRate.multiply(chargeableDistance);
    }

    /**
     * Calculate total additional charges
     * @return sum of all additional charges
     */
    public BigDecimal calculateAdditionalCharges() {
        BigDecimal total = BigDecimal.ZERO;
        
        if (fuelSurcharge != null) {
            total = total.add(fuelSurcharge);
        }
        if (insuranceRate != null) {
            total = total.add(insuranceRate);
        }
        if (cleaningFee != null) {
            total = total.add(cleaningFee);
        }
        if (deliveryFee != null) {
            total = total.add(deliveryFee);
        }
        
        return total;
    }

    /**
     * Check if capacity limit is respected
     * @param requestedCapacity requested capacity
     * @return true if within limits
     */
    public boolean isCapacityAvailable(Integer requestedCapacity) {
        if (maxCapacity == null || requestedCapacity == null) {
            return true;
        }
        return requestedCapacity <= maxCapacity;
    }

    /**
     * Check if minimum rental hours requirement is met
     * @param requestedHours requested hours
     * @return true if minimum is met
     */
    public boolean meetsMinimumRentalHours(BigDecimal requestedHours) {
        if (minimumRentalHours == null || requestedHours == null) {
            return true;
        }
        return requestedHours.compareTo(minimumRentalHours) >= 0;
    }

    /**
     * Get the best (lowest) rate from available options
     * @param rates available rates (null values ignored)
     * @return best rate or zero if no rates available
     */
    private BigDecimal getBestRate(BigDecimal... rates) {
        BigDecimal bestRate = null;
        
        for (BigDecimal rate : rates) {
            if (rate != null) {
                if (bestRate == null || rate.compareTo(bestRate) < 0) {
                    bestRate = rate;
                }
            }
        }
        
        return bestRate != null ? bestRate : BigDecimal.ZERO;
    }
}