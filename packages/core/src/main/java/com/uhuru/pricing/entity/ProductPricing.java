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
 * Product pricing configuration with tiered pricing support
 */
@Entity
@Table(name = "product_pricing",
       indexes = {
           @Index(name = "idx_product_pricing_product", columnList = "product_id"),
           @Index(name = "idx_product_pricing_type", columnList = "product_type"),
           @Index(name = "idx_product_pricing_dates", columnList = "effective_date, end_date"),
           @Index(name = "idx_product_pricing_active", columnList = "is_active"),
           @Index(name = "idx_product_pricing_currency", columnList = "currency_code"),
           @Index(name = "idx_product_pricing_model", columnList = "pricing_model")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"id"})
public class ProductPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Product Reference
    @Column(name = "product_id", nullable = false)
    @NotNull(message = "Product ID is required")
    private Long productId; // External reference to product

    @Column(name = "product_type", nullable = false, length = 50)
    @NotBlank(message = "Product type is required")
    @Size(max = 50, message = "Product type must not exceed 50 characters")
    private String productType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private PricingCategory category;

    // Base Pricing
    @Column(name = "base_price", nullable = false, precision = 15, scale = 2)
    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Base price must be non-negative")
    private BigDecimal basePrice;

    // Capacity-based Pricing
    @Column(name = "price_per_person", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Price per person must be non-negative")
    private BigDecimal pricePerPerson;

    @Column(name = "group_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Group rate must be non-negative")
    private BigDecimal groupRate;

    @Column(name = "minimum_charge", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Minimum charge must be non-negative")
    private BigDecimal minimumCharge;

    @Column(name = "maximum_capacity")
    @Min(value = 1, message = "Maximum capacity must be at least 1")
    private Integer maximumCapacity;

    // Tiered Pricing (for capacity-based pricing)
    @Column(name = "price_1_pax", precision = 15, scale = 2)
    private BigDecimal price1Pax;

    @Column(name = "price_2_pax", precision = 15, scale = 2)
    private BigDecimal price2Pax;

    @Column(name = "price_3_pax", precision = 15, scale = 2)
    private BigDecimal price3Pax;

    @Column(name = "price_4_pax", precision = 15, scale = 2)
    private BigDecimal price4Pax;

    @Column(name = "price_5_pax", precision = 15, scale = 2)
    private BigDecimal price5Pax;

    @Column(name = "price_6_pax", precision = 15, scale = 2)
    private BigDecimal price6Pax;

    @Column(name = "price_7_pax", precision = 15, scale = 2)
    private BigDecimal price7Pax;

    @Column(name = "price_8_pax", precision = 15, scale = 2)
    private BigDecimal price8Pax;

    @Column(name = "price_9_pax", precision = 15, scale = 2)
    private BigDecimal price9Pax;

    @Column(name = "price_10_pax", precision = 15, scale = 2)
    private BigDecimal price10Pax;

    @Column(name = "price_11_pax", precision = 15, scale = 2)
    private BigDecimal price11Pax;

    @Column(name = "price_12_pax", precision = 15, scale = 2)
    private BigDecimal price12Pax;

    @Column(name = "price_13_pax", precision = 15, scale = 2)
    private BigDecimal price13Pax;

    @Column(name = "price_14_pax", precision = 15, scale = 2)
    private BigDecimal price14Pax;

    @Column(name = "price_15_pax", precision = 15, scale = 2)
    private BigDecimal price15Pax;

    @Column(name = "price_16_pax", precision = 15, scale = 2)
    private BigDecimal price16Pax;

    // Bulk Pricing
    @Column(name = "bulk_discount_threshold")
    @Min(value = 1, message = "Bulk discount threshold must be at least 1")
    private Integer bulkDiscountThreshold;

    @Column(name = "bulk_discount_percentage", precision = 5, scale = 2)
    @DecimalMin(value = "0.0", message = "Bulk discount percentage must be non-negative")
    @DecimalMax(value = "100.0", message = "Bulk discount percentage cannot exceed 100%")
    private BigDecimal bulkDiscountPercentage;

    @Column(name = "bulk_discount_amount", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Bulk discount amount must be non-negative")
    private BigDecimal bulkDiscountAmount;

    // Time-based Modifiers
    @Column(name = "seasonal_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "0.1", message = "Seasonal multiplier must be at least 0.1")
    @Builder.Default
    private BigDecimal seasonalMultiplier = new BigDecimal("1.0");

    @Column(name = "weekend_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "0.1", message = "Weekend multiplier must be at least 0.1")
    @Builder.Default
    private BigDecimal weekendMultiplier = new BigDecimal("1.0");

    @Column(name = "holiday_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "0.1", message = "Holiday multiplier must be at least 0.1")
    @Builder.Default
    private BigDecimal holidayMultiplier = new BigDecimal("1.0");

    @Column(name = "peak_hour_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "0.1", message = "Peak hour multiplier must be at least 0.1")
    @Builder.Default
    private BigDecimal peakHourMultiplier = new BigDecimal("1.0");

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

    // Pricing Rules
    @Column(name = "allows_discounts")
    @Builder.Default
    private Boolean allowsDiscounts = true;

    @Column(name = "markup_percentage", precision = 5, scale = 2)
    @DecimalMin(value = "0.0", message = "Markup percentage must be non-negative")
    @Builder.Default
    private BigDecimal markupPercentage = BigDecimal.ZERO;

    @Column(name = "commission_percentage", precision = 5, scale = 2)
    @DecimalMin(value = "0.0", message = "Commission percentage must be non-negative")
    @Builder.Default
    private BigDecimal commissionPercentage = BigDecimal.ZERO;

    // Metadata
    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_model", nullable = false, length = 20)
    @NotNull(message = "Pricing model is required")
    @Builder.Default
    private PricingModel pricingModel = PricingModel.FIXED;

    @Column(name = "tax_inclusive")
    @Builder.Default
    private Boolean taxInclusive = false;

    @Column(name = "requires_quote")
    @Builder.Default
    private Boolean requiresQuote = false;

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
     * Enum for pricing models
     */
    public enum PricingModel {
        FIXED("Fixed Price"),
        DYNAMIC("Dynamic Pricing"),
        TIERED("Tiered Pricing"),
        NEGOTIABLE("Negotiable");

        private final String displayName;

        PricingModel(String displayName) {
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
        if (pricingModel == null) {
            pricingModel = PricingModel.FIXED;
        }
        if (allowsDiscounts == null) {
            allowsDiscounts = true;
        }
        if (taxInclusive == null) {
            taxInclusive = false;
        }
        if (requiresQuote == null) {
            requiresQuote = false;
        }
        setDefaultMultipliers();
        validateDateRange();
        validateBulkDiscount();
    }

    /**
     * Pre-update callback to validate dates and discounts
     */
    @PreUpdate
    protected void onUpdate() {
        validateDateRange();
        validateBulkDiscount();
    }

    /**
     * Set default multiplier values if null
     */
    private void setDefaultMultipliers() {
        if (seasonalMultiplier == null) {
            seasonalMultiplier = new BigDecimal("1.0");
        }
        if (weekendMultiplier == null) {
            weekendMultiplier = new BigDecimal("1.0");
        }
        if (holidayMultiplier == null) {
            holidayMultiplier = new BigDecimal("1.0");
        }
        if (peakHourMultiplier == null) {
            peakHourMultiplier = new BigDecimal("1.0");
        }
        if (markupPercentage == null) {
            markupPercentage = BigDecimal.ZERO;
        }
        if (commissionPercentage == null) {
            commissionPercentage = BigDecimal.ZERO;
        }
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
     * Validate bulk discount configuration
     */
    private void validateBulkDiscount() {
        if (bulkDiscountPercentage != null && (bulkDiscountPercentage.compareTo(BigDecimal.ZERO) < 0 || 
            bulkDiscountPercentage.compareTo(new BigDecimal("100")) > 0)) {
            throw new IllegalArgumentException("Bulk discount percentage must be between 0 and 100");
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
     * Get tiered price for specific number of participants
     * @param participants number of participants
     * @return tiered price or null if not available
     */
    public BigDecimal getTieredPrice(int participants) {
        return switch (participants) {
            case 1 -> price1Pax;
            case 2 -> price2Pax;
            case 3 -> price3Pax;
            case 4 -> price4Pax;
            case 5 -> price5Pax;
            case 6 -> price6Pax;
            case 7 -> price7Pax;
            case 8 -> price8Pax;
            case 9 -> price9Pax;
            case 10 -> price10Pax;
            case 11 -> price11Pax;
            case 12 -> price12Pax;
            case 13 -> price13Pax;
            case 14 -> price14Pax;
            case 15 -> price15Pax;
            case 16 -> price16Pax;
            default -> null;
        };
    }

    /**
     * Calculate price for given number of participants
     * @param participants number of participants
     * @return calculated price
     */
    public BigDecimal calculatePrice(int participants) {
        if (participants <= 0) {
            return BigDecimal.ZERO;
        }

        // Check capacity limit
        if (maximumCapacity != null && participants > maximumCapacity) {
            throw new IllegalArgumentException("Participants exceed maximum capacity of " + maximumCapacity);
        }

        BigDecimal calculatedPrice;

        // Try tiered pricing first
        if (pricingModel == PricingModel.TIERED) {
            BigDecimal tieredPrice = getTieredPrice(participants);
            if (tieredPrice != null) {
                calculatedPrice = tieredPrice;
            } else {
                // Fall back to per-person or group rate
                calculatedPrice = calculateFallbackPrice(participants);
            }
        } else {
            calculatedPrice = calculateFallbackPrice(participants);
        }

        // Apply minimum charge if set
        if (minimumCharge != null && calculatedPrice.compareTo(minimumCharge) < 0) {
            calculatedPrice = minimumCharge;
        }

        // Apply bulk discount if applicable
        calculatedPrice = applyBulkDiscount(calculatedPrice, participants);

        return calculatedPrice;
    }

    /**
     * Calculate fallback price when tiered pricing is not available
     * @param participants number of participants
     * @return calculated price
     */
    private BigDecimal calculateFallbackPrice(int participants) {
        if (pricePerPerson != null) {
            return pricePerPerson.multiply(new BigDecimal(participants));
        } else if (groupRate != null) {
            return groupRate;
        } else {
            return basePrice;
        }
    }

    /**
     * Apply bulk discount if conditions are met
     * @param price original price
     * @param participants number of participants
     * @return price after bulk discount
     */
    private BigDecimal applyBulkDiscount(BigDecimal price, int participants) {
        if (bulkDiscountThreshold == null || participants < bulkDiscountThreshold) {
            return price;
        }

        if (bulkDiscountAmount != null) {
            return price.subtract(bulkDiscountAmount);
        } else if (bulkDiscountPercentage != null) {
            BigDecimal discountAmount = price.multiply(bulkDiscountPercentage).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
            return price.subtract(discountAmount);
        }

        return price;
    }

    /**
     * Apply time-based multipliers
     * @param basePrice base price to modify
     * @param isWeekend true if weekend
     * @param isHoliday true if holiday
     * @param isPeakHour true if peak hour
     * @return price with multipliers applied
     */
    public BigDecimal applyTimeMultipliers(BigDecimal basePrice, boolean isWeekend, boolean isHoliday, boolean isPeakHour) {
        BigDecimal adjustedPrice = basePrice;

        if (isHoliday && holidayMultiplier != null) {
            adjustedPrice = adjustedPrice.multiply(holidayMultiplier);
        } else if (isWeekend && weekendMultiplier != null) {
            adjustedPrice = adjustedPrice.multiply(weekendMultiplier);
        }

        if (isPeakHour && peakHourMultiplier != null) {
            adjustedPrice = adjustedPrice.multiply(peakHourMultiplier);
        }

        if (seasonalMultiplier != null && seasonalMultiplier.compareTo(new BigDecimal("1.0")) != 0) {
            adjustedPrice = adjustedPrice.multiply(seasonalMultiplier);
        }

        return adjustedPrice;
    }

    /**
     * Check if capacity is available for requested participants
     * @param requestedParticipants requested number of participants
     * @return true if capacity is available
     */
    public boolean isCapacityAvailable(int requestedParticipants) {
        return maximumCapacity == null || requestedParticipants <= maximumCapacity;
    }

    /**
     * Check if discounts are allowed for this product
     * @return true if discounts are allowed
     */
    public boolean allowsDiscounts() {
        return Boolean.TRUE.equals(allowsDiscounts);
    }

    /**
     * Check if a quote is required for this product
     * @return true if quote is required
     */
    public boolean requiresQuote() {
        return Boolean.TRUE.equals(requiresQuote);
    }

    /**
     * Check if pricing is tax inclusive
     * @return true if tax is included in price
     */
    public boolean isTaxInclusive() {
        return Boolean.TRUE.equals(taxInclusive);
    }
}