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
 * Currency exchange rate entity for multi-currency pricing support
 */
@Entity
@Table(name = "currency_rates", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"from_currency", "to_currency", "rate_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"id"})
public class CurrencyRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "from_currency", nullable = false, length = 3)
    @NotBlank(message = "From currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    private String fromCurrency;

    @Column(name = "to_currency", nullable = false, length = 3)
    @NotBlank(message = "To currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    private String toCurrency;

    @Column(name = "exchange_rate", nullable = false, precision = 15, scale = 8)
    @NotNull(message = "Exchange rate is required")
    @DecimalMin(value = "0.0", exclusive = true, message = "Exchange rate must be positive")
    private BigDecimal exchangeRate;

    @Column(name = "rate_date", nullable = false)
    @NotNull(message = "Rate date is required")
    private LocalDate rateDate;

    @Column(name = "source", length = 50)
    @Builder.Default
    private String source = "MANUAL";

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Audit fields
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

    /**
     * Pre-persist callback to set default values
     */
    @PrePersist
    protected void onCreate() {
        if (rateDate == null) {
            rateDate = LocalDate.now();
        }
        if (source == null) {
            source = "MANUAL";
        }
        if (isActive == null) {
            isActive = true;
        }
    }

    /**
     * Pre-update callback to update audit fields
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Get the inverse exchange rate
     * @return inverse rate (1 / exchangeRate)
     */
    public BigDecimal getInverseRate() {
        return BigDecimal.ONE.divide(exchangeRate, 8, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Check if this rate is current (today's date)
     * @return true if rate is for today
     */
    public boolean isCurrent() {
        return rateDate.equals(LocalDate.now());
    }

    /**
     * Convert amount using this exchange rate
     * @param amount amount to convert
     * @return converted amount
     */
    public BigDecimal convert(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(exchangeRate);
    }
}