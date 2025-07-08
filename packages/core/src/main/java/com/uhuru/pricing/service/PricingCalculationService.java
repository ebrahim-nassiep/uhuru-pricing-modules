package com.uhuru.pricing.service;

import com.uhuru.pricing.entity.*;
import com.uhuru.pricing.repository.*;
import com.uhuru.pricing.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for calculating prices based on various factors and business rules
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class PricingCalculationService {

    private final StaffPricingRepository staffPricingRepository;
    private final VehiclePricingRepository vehiclePricingRepository;
    private final ProductPricingRepository productPricingRepository;
    private final CurrencyRateRepository currencyRateRepository;
    private final PricingRuleService pricingRuleService;
    private final CurrencyConversionService currencyConversionService;

    /**
     * Calculate price for a pricing request
     * @param request pricing calculation request
     * @return calculated price result
     */
    public PriceCalculationResult calculatePrice(PriceCalculationRequest request) {
        log.info("Calculating price for item type: {}, item ID: {}", request.getItemType(), request.getItemId());

        try {
            // Validate request
            validatePriceRequest(request);

            // Get base pricing based on item type
            BasePricingInfo basePricing = getBasePricing(request);
            
            if (basePricing == null) {
                throw new IllegalArgumentException("No pricing found for item type: " + request.getItemType() + 
                                                 ", item ID: " + request.getItemId());
            }

            // Calculate base price
            BigDecimal basePrice = calculateBasePrice(basePricing, request);
            
            // Create calculation result
            PriceCalculationResult result = PriceCalculationResult.builder()
                .itemType(request.getItemType())
                .itemId(request.getItemId())
                .itemName(basePricing.getItemName())
                .basePrice(basePrice)
                .quantity(request.getQuantity() != null ? request.getQuantity() : 1)
                .currency(request.getCurrency() != null ? request.getCurrency() : basePricing.getCurrency())
                .calculationDate(LocalDateTime.now())
                .effectiveDate(LocalDate.now())
                .breakdown(new ArrayList<>())
                .appliedRules(new ArrayList<>())
                .build();

            // Add base price to breakdown
            result.getBreakdown().add(PriceBreakdownItem.builder()
                .itemName("Base Price")
                .itemType("BASE")
                .description(getBasePriceDescription(basePricing, request))
                .quantity(result.getQuantity())
                .unitPrice(basePrice.divide(BigDecimal.valueOf(result.getQuantity()), 2, RoundingMode.HALF_UP))
                .amount(basePrice)
                .currency(result.getCurrency())
                .build());

            // Calculate subtotal
            BigDecimal subtotal = basePrice;
            result.setSubtotal(subtotal);

            // Apply business rules if requested
            if (Boolean.TRUE.equals(request.getApplyBusinessRules())) {
                applyBusinessRules(result, request, basePricing);
            }

            // Convert currency if needed
            if (request.getCurrency() != null && !request.getCurrency().equals(basePricing.getCurrency())) {
                convertCurrency(result, basePricing.getCurrency(), request.getCurrency());
            }

            // Calculate final amounts
            calculateFinalAmounts(result);

            // Set expiration (default 24 hours)
            result.setExpiresAt(LocalDateTime.now().plusHours(24));

            log.info("Price calculation completed. Final amount: {} {}", 
                     result.getTotalAmount(), result.getCurrency());

            return result;

        } catch (Exception e) {
            log.error("Error calculating price for request: {}", request, e);
            throw new RuntimeException("Price calculation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Validate pricing request
     * @param request request to validate
     */
    private void validatePriceRequest(PriceCalculationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Price request cannot be null");
        }
        if (request.getItemType() == null) {
            throw new IllegalArgumentException("Item type is required");
        }
        if (request.getItemId() == null) {
            throw new IllegalArgumentException("Item ID is required");
        }
        if (request.getQuantity() != null && request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (request.getDuration() != null && request.getDuration().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (request.getDistance() != null && request.getDistance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
    }

    /**
     * Get base pricing information based on item type
     * @param request pricing request
     * @return base pricing info
     */
    private BasePricingInfo getBasePricing(PriceCalculationRequest request) {
        LocalDate effectiveDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();

        return switch (request.getItemType()) {
            case STAFF -> getStaffPricing(request.getItemId(), effectiveDate);
            case VEHICLE -> getVehiclePricing(request.getItemId(), effectiveDate);
            case PRODUCT -> getProductPricing(request.getItemId(), effectiveDate);
            default -> throw new IllegalArgumentException("Unsupported item type: " + request.getItemType());
        };
    }

    /**
     * Get staff pricing information
     * @param staffId staff ID
     * @param effectiveDate effective date
     * @return staff pricing info
     */
    private BasePricingInfo getStaffPricing(Long staffId, LocalDate effectiveDate) {
        Optional<StaffPricing> pricing = staffPricingRepository.findCurrentPricingByStaffId(staffId, effectiveDate);
        
        return pricing.map(sp -> BasePricingInfo.builder()
            .itemId(staffId)
            .itemName(sp.getStaffRole())
            .basePrice(sp.getHourlyRate() != null ? sp.getHourlyRate() : sp.getDailyRate())
            .currency(sp.getCurrencyCode())
            .pricingEntity(sp)
            .build())
            .orElse(null);
    }

    /**
     * Get vehicle pricing information
     * @param vehicleId vehicle ID
     * @param effectiveDate effective date
     * @return vehicle pricing info
     */
    private BasePricingInfo getVehiclePricing(Long vehicleId, LocalDate effectiveDate) {
        // This would typically involve a repository call to find current vehicle pricing
        // For now, we'll simulate it
        return null; // Implementation depends on VehiclePricingRepository
    }

    /**
     * Get product pricing information
     * @param productId product ID
     * @param effectiveDate effective date
     * @return product pricing info
     */
    private BasePricingInfo getProductPricing(Long productId, LocalDate effectiveDate) {
        // This would typically involve a repository call to find current product pricing
        // For now, we'll simulate it
        return null; // Implementation depends on ProductPricingRepository
    }

    /**
     * Calculate base price based on pricing info and request parameters
     * @param basePricing base pricing information
     * @param request pricing request
     * @return calculated base price
     */
    private BigDecimal calculateBasePrice(BasePricingInfo basePricing, PriceCalculationRequest request) {
        BigDecimal basePrice = basePricing.getBasePrice();
        int quantity = request.getQuantity() != null ? request.getQuantity() : 1;

        // Apply quantity
        BigDecimal totalPrice = basePrice.multiply(BigDecimal.valueOf(quantity));

        // Apply duration if specified and applicable
        if (request.getDuration() != null && basePricing.getPricingEntity() instanceof StaffPricing) {
            StaffPricing staffPricing = (StaffPricing) basePricing.getPricingEntity();
            BigDecimal applicableRate = staffPricing.getApplicableRate(request.getDuration());
            if (applicableRate != null) {
                totalPrice = applicableRate.multiply(BigDecimal.valueOf(quantity));
            }
        }

        // Apply distance if specified and applicable
        if (request.getDistance() != null && basePricing.getPricingEntity() instanceof VehiclePricing) {
            VehiclePricing vehiclePricing = (VehiclePricing) basePricing.getPricingEntity();
            BigDecimal distanceCost = vehiclePricing.calculateDistanceCost(request.getDistance());
            totalPrice = totalPrice.add(distanceCost.multiply(BigDecimal.valueOf(quantity)));
        }

        return totalPrice;
    }

    /**
     * Get description for base price calculation
     * @param basePricing base pricing info
     * @param request pricing request
     * @return description string
     */
    private String getBasePriceDescription(BasePricingInfo basePricing, PriceCalculationRequest request) {
        StringBuilder description = new StringBuilder();
        description.append(basePricing.getItemName());
        
        if (request.getDuration() != null) {
            description.append(" (").append(request.getDuration()).append(" hours)");
        }
        
        if (request.getDistance() != null && request.getDistance().compareTo(BigDecimal.ZERO) > 0) {
            description.append(" + ").append(request.getDistance()).append(" km");
        }
        
        return description.toString();
    }

    /**
     * Apply business rules to calculation result
     * @param result calculation result to modify
     * @param request original request
     * @param basePricing base pricing info
     */
    private void applyBusinessRules(PriceCalculationResult result, PriceCalculationRequest request, 
                                   BasePricingInfo basePricing) {
        // Apply pricing rules using the pricing rule service
        List<AppliedPricingRule> appliedRules = pricingRuleService.applyRules(
            result.getSubtotal(), 
            request,
            basePricing
        );

        result.setAppliedRules(appliedRules);

        // Calculate discount and surcharge amounts
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal surchargeAmount = BigDecimal.ZERO;

        for (AppliedPricingRule rule : appliedRules) {
            if (rule.getAppliedAmount().compareTo(BigDecimal.ZERO) < 0) {
                discountAmount = discountAmount.add(rule.getAppliedAmount().abs());
            } else {
                surchargeAmount = surchargeAmount.add(rule.getAppliedAmount());
            }

            // Add rule to breakdown
            result.getBreakdown().add(PriceBreakdownItem.builder()
                .itemName(rule.getRuleName())
                .itemType(rule.getAppliedAmount().compareTo(BigDecimal.ZERO) < 0 ? "DISCOUNT" : "SURCHARGE")
                .description(rule.getDescription())
                .quantity(1)
                .unitPrice(rule.getAppliedAmount())
                .amount(rule.getAppliedAmount())
                .currency(result.getCurrency())
                .ruleId(rule.getRuleId())
                .build());
        }

        result.setDiscountAmount(discountAmount);
        result.setSurchargeAmount(surchargeAmount);
    }

    /**
     * Convert currency for the entire calculation result
     * @param result calculation result to convert
     * @param fromCurrency original currency
     * @param toCurrency target currency
     */
    private void convertCurrency(PriceCalculationResult result, String fromCurrency, String toCurrency) {
        BigDecimal exchangeRate = currencyConversionService.getExchangeRate(fromCurrency, toCurrency);
        
        if (exchangeRate == null) {
            log.warn("No exchange rate found for {} to {}. Using original currency.", fromCurrency, toCurrency);
            return;
        }

        // Convert all amounts
        result.setBasePrice(convertAmount(result.getBasePrice(), exchangeRate));
        result.setSubtotal(convertAmount(result.getSubtotal(), exchangeRate));
        result.setDiscountAmount(convertAmount(result.getDiscountAmount(), exchangeRate));
        result.setSurchargeAmount(convertAmount(result.getSurchargeAmount(), exchangeRate));
        result.setTaxAmount(convertAmount(result.getTaxAmount(), exchangeRate));

        // Convert breakdown items
        for (PriceBreakdownItem item : result.getBreakdown()) {
            item.setUnitPrice(convertAmount(item.getUnitPrice(), exchangeRate));
            item.setAmount(convertAmount(item.getAmount(), exchangeRate));
            item.setCurrency(toCurrency);
        }

        result.setCurrency(toCurrency);
    }

    /**
     * Convert a single amount using exchange rate
     * @param amount amount to convert
     * @param exchangeRate exchange rate
     * @return converted amount
     */
    private BigDecimal convertAmount(BigDecimal amount, BigDecimal exchangeRate) {
        if (amount == null || exchangeRate == null) {
            return amount;
        }
        return amount.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate final amounts for the result
     * @param result calculation result
     */
    private void calculateFinalAmounts(PriceCalculationResult result) {
        BigDecimal total = result.getSubtotal();
        
        if (result.getDiscountAmount() != null) {
            total = total.subtract(result.getDiscountAmount());
        }
        
        if (result.getSurchargeAmount() != null) {
            total = total.add(result.getSurchargeAmount());
        }
        
        if (result.getTaxAmount() != null) {
            total = total.add(result.getTaxAmount());
        }

        result.setTotalAmount(total);
    }

    /**
     * Helper class for base pricing information
     */
    @lombok.Data
    @lombok.Builder
    private static class BasePricingInfo {
        private Long itemId;
        private String itemName;
        private BigDecimal basePrice;
        private String currency;
        private Object pricingEntity; // Can be StaffPricing, VehiclePricing, or ProductPricing
    }
}