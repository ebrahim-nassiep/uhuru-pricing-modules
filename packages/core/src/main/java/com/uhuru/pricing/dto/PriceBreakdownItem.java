package com.uhuru.pricing.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO representing a single item in the price breakdown
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceBreakdownItem {

    private String itemName;
    private PriceItemType itemType;
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private String currency;
    private Long ruleId; // If this item resulted from a pricing rule

    /**
     * Enum for price breakdown item types
     */
    public enum PriceItemType {
        BASE("Base Price"),
        DISCOUNT("Discount"),
        SURCHARGE("Surcharge"),
        TAX("Tax"),
        FEE("Fee"),
        SHIPPING("Shipping"),
        INSURANCE("Insurance"),
        DEPOSIT("Deposit"),
        ADJUSTMENT("Adjustment");

        private final String displayName;

        PriceItemType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Check if this is a negative amount (discount, refund, etc.)
     * @return true if amount is negative
     */
    public boolean isNegativeAmount() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Check if this is a positive amount (charge, fee, etc.)
     * @return true if amount is positive
     */
    public boolean isPositiveAmount() {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Get the absolute value of the amount
     * @return absolute amount
     */
    public BigDecimal getAbsoluteAmount() {
        return amount != null ? amount.abs() : BigDecimal.ZERO;
    }

    /**
     * Check if this item is tax-related
     * @return true if item type is tax
     */
    public boolean isTax() {
        return itemType == PriceItemType.TAX;
    }

    /**
     * Check if this item is a discount
     * @return true if item type is discount or amount is negative
     */
    public boolean isDiscount() {
        return itemType == PriceItemType.DISCOUNT || isNegativeAmount();
    }

    /**
     * Check if this item is a surcharge or fee
     * @return true if item type is surcharge or fee
     */
    public boolean isSurchargeOrFee() {
        return itemType == PriceItemType.SURCHARGE || 
               itemType == PriceItemType.FEE ||
               itemType == PriceItemType.SHIPPING ||
               itemType == PriceItemType.INSURANCE;
    }

    /**
     * Check if this item is the base price
     * @return true if item type is base
     */
    public boolean isBasePrice() {
        return itemType == PriceItemType.BASE;
    }

    /**
     * Get a formatted display string for the item
     * @return formatted display string
     */
    public String getDisplayString() {
        StringBuilder display = new StringBuilder();
        
        display.append(itemName);
        
        if (quantity != null && quantity > 1) {
            display.append(" (").append(quantity).append(" x ");
            display.append(currency).append(" ").append(unitPrice).append(")");
        }
        
        if (description != null && !description.isEmpty()) {
            display.append(" - ").append(description);
        }
        
        return display.toString();
    }

    /**
     * Get the item type display name
     * @return display name of item type
     */
    public String getItemTypeDisplayName() {
        return itemType != null ? itemType.getDisplayName() : "Unknown";
    }

    /**
     * Calculate the percentage of this item relative to a total amount
     * @param totalAmount total amount to calculate percentage against
     * @return percentage of total
     */
    public BigDecimal getPercentageOfTotal(BigDecimal totalAmount) {
        if (amount == null || totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return getAbsoluteAmount().multiply(new BigDecimal("100"))
                .divide(totalAmount.abs(), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Get a short summary of the item
     * @return short summary
     */
    public String getShortSummary() {
        StringBuilder summary = new StringBuilder();
        
        summary.append(itemName).append(": ");
        summary.append(currency).append(" ").append(amount);
        
        if (quantity != null && quantity > 1) {
            summary.append(" (").append(quantity).append(" units)");
        }
        
        return summary.toString();
    }

    /**
     * Validate the breakdown item for consistency
     * @throws IllegalArgumentException if validation fails
     */
    public void validate() {
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty");
        }
        
        if (itemType == null) {
            throw new IllegalArgumentException("Item type is required");
        }
        
        if (amount == null) {
            throw new IllegalArgumentException("Amount is required");
        }
        
        if (currency == null || currency.trim().isEmpty()) {
            throw new IllegalArgumentException("Currency is required");
        }
        
        if (quantity != null && quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        if (unitPrice != null && quantity != null) {
            BigDecimal expectedAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
            if (expectedAmount.subtract(amount).abs().compareTo(new BigDecimal("0.01")) > 0) {
                throw new IllegalArgumentException("Amount does not match unit price * quantity");
            }
        }
    }

    /**
     * Check if this item contributes to the total cost (positive) or reduces it (negative)
     * @return true if this item increases the total cost
     */
    public boolean contributesToTotal() {
        return !isNegativeAmount();
    }

    /**
     * Get the unit price (calculate if not set)
     * @return unit price
     */
    public BigDecimal getEffectiveUnitPrice() {
        if (unitPrice != null) {
            return unitPrice;
        }
        
        if (quantity != null && quantity > 0 && amount != null) {
            return amount.divide(BigDecimal.valueOf(quantity), 2, BigDecimal.ROUND_HALF_UP);
        }
        
        return amount != null ? amount : BigDecimal.ZERO;
    }

    /**
     * Check if this item should be highlighted in displays (significant amounts)
     * @param threshold significance threshold
     * @return true if amount exceeds threshold
     */
    public boolean isSignificant(BigDecimal threshold) {
        if (threshold == null) {
            return true;
        }
        return getAbsoluteAmount().compareTo(threshold) >= 0;
    }
}