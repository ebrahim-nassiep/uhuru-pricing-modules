package com.uhuru.pricing.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Result DTO for price calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceCalculationResult {

    // Item identification
    private PriceCalculationRequest.PricingItemType itemType;
    private Long itemId;
    private String itemName;

    // Basic pricing
    private BigDecimal basePrice;
    private Integer quantity;
    private BigDecimal subtotal;

    // Applied modifiers
    private List<AppliedPricingRule> appliedRules;
    private BigDecimal discountAmount;
    private BigDecimal surchargeAmount;
    private BigDecimal taxAmount;

    // Final pricing
    private BigDecimal totalAmount;
    private String currency;

    // Breakdown
    private List<PriceBreakdownItem> breakdown;

    // Calculation metadata
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime calculationDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;

    private String calculationId;

    // Additional information
    private List<String> warnings;
    private List<String> notes;
    private String terms;

    /**
     * Get the effective discount percentage
     * @return discount percentage based on subtotal
     */
    public BigDecimal getDiscountPercentage() {
        if (discountAmount == null || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return discountAmount.multiply(new BigDecimal("100"))
                .divide(subtotal, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Get the effective surcharge percentage
     * @return surcharge percentage based on subtotal
     */
    public BigDecimal getSurchargePercentage() {
        if (surchargeAmount == null || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return surchargeAmount.multiply(new BigDecimal("100"))
                .divide(subtotal, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Get the effective tax percentage
     * @return tax percentage based on subtotal
     */
    public BigDecimal getTaxPercentage() {
        if (taxAmount == null || subtotal == null || subtotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return taxAmount.multiply(new BigDecimal("100"))
                .divide(subtotal, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Check if the calculation has expired
     * @return true if expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Check if any discounts were applied
     * @return true if discounts were applied
     */
    public boolean hasDiscounts() {
        return discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if any surcharges were applied
     * @return true if surcharges were applied
     */
    public boolean hasSurcharges() {
        return surchargeAmount != null && surchargeAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if taxes were applied
     * @return true if taxes were applied
     */
    public boolean hasTaxes() {
        return taxAmount != null && taxAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if any warnings were generated
     * @return true if warnings exist
     */
    public boolean hasWarnings() {
        return warnings != null && !warnings.isEmpty();
    }

    /**
     * Get the savings amount (discounts minus surcharges)
     * @return net savings (positive = savings, negative = additional cost)
     */
    public BigDecimal getNetSavings() {
        BigDecimal savings = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal additional = surchargeAmount != null ? surchargeAmount : BigDecimal.ZERO;
        return savings.subtract(additional);
    }

    /**
     * Get the total number of applied rules
     * @return count of applied rules
     */
    public int getAppliedRulesCount() {
        return appliedRules != null ? appliedRules.size() : 0;
    }

    /**
     * Get unit price (total amount divided by quantity)
     * @return unit price
     */
    public BigDecimal getUnitPrice() {
        if (totalAmount == null || quantity == null || quantity == 0) {
            return BigDecimal.ZERO;
        }
        return totalAmount.divide(BigDecimal.valueOf(quantity), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Get markup from base price to total price
     * @return markup percentage
     */
    public BigDecimal getMarkupPercentage() {
        if (basePrice == null || totalAmount == null || basePrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal markup = totalAmount.subtract(basePrice);
        return markup.multiply(new BigDecimal("100"))
                .divide(basePrice, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Add a warning message
     * @param warning warning message to add
     */
    public void addWarning(String warning) {
        if (warnings == null) {
            warnings = new java.util.ArrayList<>();
        }
        warnings.add(warning);
    }

    /**
     * Add a note
     * @param note note to add
     */
    public void addNote(String note) {
        if (notes == null) {
            notes = new java.util.ArrayList<>();
        }
        notes.add(note);
    }

    /**
     * Get a summary of the calculation
     * @return calculation summary
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append(itemName).append(" - ");
        summary.append(quantity).append(" x ").append(currency).append(" ");
        summary.append(getUnitPrice()).append(" = ").append(currency).append(" ");
        summary.append(totalAmount);
        
        if (hasDiscounts()) {
            summary.append(" (").append(getDiscountPercentage()).append("% discount)");
        }
        
        if (hasSurcharges()) {
            summary.append(" (+").append(getSurchargePercentage()).append("% surcharge)");
        }
        
        return summary.toString();
    }

    /**
     * Check if the calculation result is valid
     * @return true if valid
     */
    public boolean isValid() {
        return totalAmount != null && 
               totalAmount.compareTo(BigDecimal.ZERO) >= 0 && 
               currency != null && 
               !currency.isEmpty() &&
               !isExpired();
    }

    /**
     * Get time until expiration in minutes
     * @return minutes until expiration, null if no expiration set
     */
    public Long getMinutesUntilExpiration() {
        if (expiresAt == null) {
            return null;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(expiresAt)) {
            return 0L; // Already expired
        }
        
        return java.time.temporal.ChronoUnit.MINUTES.between(now, expiresAt);
    }
}