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
 * Staff pricing configuration for human resources and labor rates
 */
@Entity
@Table(name = "staff_pricing",
       indexes = {
           @Index(name = "idx_staff_pricing_staff", columnList = "staff_id"),
           @Index(name = "idx_staff_pricing_role", columnList = "staff_role"),
           @Index(name = "idx_staff_pricing_dates", columnList = "effective_date, end_date"),
           @Index(name = "idx_staff_pricing_active", columnList = "is_active"),
           @Index(name = "idx_staff_pricing_currency", columnList = "currency_code")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"id"})
public class StaffPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Staff Reference
    @Column(name = "staff_id")
    private Long staffId; // External reference to staff/user

    @Column(name = "staff_role", nullable = false, length = 50)
    @NotBlank(message = "Staff role is required")
    @Size(max = 50, message = "Staff role must not exceed 50 characters")
    private String staffRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private PricingCategory category;

    // Time-based Rates
    @Column(name = "hourly_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Hourly rate must be non-negative")
    private BigDecimal hourlyRate;

    @Column(name = "daily_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Daily rate must be non-negative")
    private BigDecimal dailyRate;

    @Column(name = "weekly_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Weekly rate must be non-negative")
    private BigDecimal weeklyRate;

    @Column(name = "monthly_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Monthly rate must be non-negative")
    private BigDecimal monthlyRate;

    // Premium Rates
    @Column(name = "overtime_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Overtime rate must be non-negative")
    private BigDecimal overtimeRate;

    @Column(name = "weekend_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Weekend rate must be non-negative")
    private BigDecimal weekendRate;

    @Column(name = "holiday_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Holiday rate must be non-negative")
    private BigDecimal holidayRate;

    @Column(name = "night_rate", precision = 15, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Night rate must be non-negative")
    private BigDecimal nightRate;

    // Rate Multipliers
    @Column(name = "overtime_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "1.0", message = "Overtime multiplier must be at least 1.0")
    @Builder.Default
    private BigDecimal overtimeMultiplier = new BigDecimal("1.50");

    @Column(name = "weekend_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "1.0", message = "Weekend multiplier must be at least 1.0")
    @Builder.Default
    private BigDecimal weekendMultiplier = new BigDecimal("1.30");

    @Column(name = "holiday_multiplier", precision = 5, scale = 2)
    @DecimalMin(value = "1.0", message = "Holiday multiplier must be at least 1.0")
    @Builder.Default
    private BigDecimal holidayMultiplier = new BigDecimal("2.00");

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
    @Column(name = "skill_level", length = 20)
    @Builder.Default
    private QualityLevel skillLevel = QualityLevel.STANDARD;

    @Column(name = "minimum_hours", precision = 5, scale = 2)
    @DecimalMin(value = "0.5", message = "Minimum hours must be at least 0.5")
    @Builder.Default
    private BigDecimal minimumHours = new BigDecimal("1.0");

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
     * Enum for skill/quality levels
     */
    public enum QualityLevel {
        TRAINEE("Trainee"),
        STANDARD("Standard"),
        EXPERIENCED("Experienced"),
        EXPERT("Expert"),
        SPECIALIST("Specialist");

        private final String displayName;

        QualityLevel(String displayName) {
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
        if (skillLevel == null) {
            skillLevel = QualityLevel.STANDARD;
        }
        if (minimumHours == null) {
            minimumHours = new BigDecimal("1.0");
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
     * Get the applicable rate for the given number of hours
     * @param hours number of hours
     * @return applicable rate or null if no rate available
     */
    public BigDecimal getApplicableRate(BigDecimal hours) {
        if (hours == null || hours.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        // Check if we have specific rates for different durations
        if (hours.compareTo(new BigDecimal("168")) >= 0 && weeklyRate != null) { // 1 week = 168 hours
            return weeklyRate;
        } else if (hours.compareTo(new BigDecimal("24")) >= 0 && dailyRate != null) { // 1 day = 24 hours
            return dailyRate.multiply(hours.divide(new BigDecimal("24"), 2, BigDecimal.ROUND_UP));
        } else if (hourlyRate != null) {
            return hourlyRate.multiply(hours);
        }

        return null;
    }

    /**
     * Calculate overtime rate based on hours worked
     * @param hours total hours worked
     * @return overtime-adjusted rate
     */
    public BigDecimal calculateOvertimeAdjustedRate(BigDecimal hours) {
        if (hours == null || hourlyRate == null) {
            return hourlyRate;
        }

        BigDecimal standardHours = new BigDecimal("8"); // Standard 8-hour day
        
        if (hours.compareTo(standardHours) <= 0) {
            return hourlyRate.multiply(hours);
        }

        // Calculate regular + overtime
        BigDecimal regularPay = hourlyRate.multiply(standardHours);
        BigDecimal overtimeHours = hours.subtract(standardHours);
        BigDecimal overtimeRate = hourlyRate.multiply(overtimeMultiplier != null ? overtimeMultiplier : new BigDecimal("1.5"));
        BigDecimal overtimePay = overtimeRate.multiply(overtimeHours);

        return regularPay.add(overtimePay);
    }

    /**
     * Check if minimum hours requirement is met
     * @param requestedHours requested hours
     * @return true if minimum is met
     */
    public boolean meetsMinimumHours(BigDecimal requestedHours) {
        if (minimumHours == null || requestedHours == null) {
            return true;
        }
        return requestedHours.compareTo(minimumHours) >= 0;
    }
}