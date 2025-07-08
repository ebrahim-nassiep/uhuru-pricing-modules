package com.uhuru.pricing.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO representing a pricing rule that was applied during calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppliedPricingRule {

    private Long ruleId;
    private String ruleName;
    private String ruleCode;
    private PricingRuleType ruleType;
    private PricingRuleActionType actionType;
    private BigDecimal ruleValue;
    private BigDecimal appliedAmount;
    private String description;
    private Integer priority;
    private String calculationDetails;

    /**
     * Enum for pricing rule types
     */
    public enum PricingRuleType {
        DISCOUNT("Discount"),
        SURCHARGE("Surcharge"),
        SEASONAL("Seasonal Adjustment"),
        EARLY_BIRD("Early Bird Discount"),
        LAST_MINUTE("Last Minute Premium"),
        GROUP("Group Discount"),
        LOYALTY("Loyalty Discount"),
        PROMOTIONAL("Promotional Offer");

        private final String displayName;

        PricingRuleType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Enum for pricing rule action types
     */
    public enum PricingRuleActionType {
        PERCENTAGE("Percentage"),
        FIXED_AMOUNT("Fixed Amount"),
        MULTIPLIER("Multiplier"),
        REPLACE_PRICE("Replace Price");

        private final String displayName;

        PricingRuleActionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Check if this rule represents a discount
     * @return true if applied amount is negative (discount)
     */
    public boolean isDiscount() {
        return appliedAmount != null && appliedAmount.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Check if this rule represents a surcharge
     * @return true if applied amount is positive (surcharge)
     */
    public boolean isSurcharge() {
        return appliedAmount != null && appliedAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Get the absolute value of the applied amount
     * @return absolute applied amount
     */
    public BigDecimal getAbsoluteAmount() {
        return appliedAmount != null ? appliedAmount.abs() : BigDecimal.ZERO;
    }

    /**
     * Get a formatted description of the rule application
     * @return formatted description
     */
    public String getFormattedDescription() {
        StringBuilder desc = new StringBuilder();
        
        desc.append(ruleName);
        
        if (ruleCode != null && !ruleCode.isEmpty()) {
            desc.append(" (").append(ruleCode).append(")");
        }
        
        desc.append(": ");
        
        switch (actionType) {
            case PERCENTAGE:
                desc.append(ruleValue).append("% ");
                desc.append(isDiscount() ? "discount" : "surcharge");
                break;
            case FIXED_AMOUNT:
                desc.append("Fixed ");
                desc.append(isDiscount() ? "discount" : "surcharge");
                desc.append(" of ").append(getAbsoluteAmount());
                break;
            case MULTIPLIER:
                desc.append("Rate multiplier of ").append(ruleValue);
                break;
            case REPLACE_PRICE:
                desc.append("Price replacement with ").append(ruleValue);
                break;
        }
        
        if (description != null && !description.isEmpty()) {
            desc.append(" - ").append(description);
        }
        
        return desc.toString();
    }

    /**
     * Get the rule type display name
     * @return display name of rule type
     */
    public String getRuleTypeDisplayName() {
        return ruleType != null ? ruleType.getDisplayName() : "Unknown";
    }

    /**
     * Get the action type display name
     * @return display name of action type
     */
    public String getActionTypeDisplayName() {
        return actionType != null ? actionType.getDisplayName() : "Unknown";
    }

    /**
     * Calculate the percentage impact on a base amount
     * @param baseAmount base amount to calculate percentage against
     * @return percentage impact
     */
    public BigDecimal getPercentageImpact(BigDecimal baseAmount) {
        if (appliedAmount == null || baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return appliedAmount.multiply(new BigDecimal("100"))
                .divide(baseAmount, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Check if this rule has higher priority than another rule
     * @param other other rule to compare
     * @return true if this rule has higher priority
     */
    public boolean hasHigherPriorityThan(AppliedPricingRule other) {
        if (priority == null || other == null || other.getPriority() == null) {
            return false;
        }
        // Lower number = higher priority
        return priority < other.getPriority();
    }

    /**
     * Get a short summary of the rule application
     * @return short summary
     */
    public String getShortSummary() {
        if (actionType == PricingRuleActionType.PERCENTAGE) {
            return String.format("%s: %s%.1f%%", 
                    ruleName, 
                    isDiscount() ? "-" : "+", 
                    ruleValue);
        } else {
            return String.format("%s: %s%s", 
                    ruleName, 
                    isDiscount() ? "-" : "+", 
                    getAbsoluteAmount());
        }
    }

    /**
     * Check if the rule application is significant (above threshold)
     * @param threshold minimum threshold for significance
     * @return true if applied amount exceeds threshold
     */
    public boolean isSignificant(BigDecimal threshold) {
        if (threshold == null) {
            return true;
        }
        return getAbsoluteAmount().compareTo(threshold) >= 0;
    }
}