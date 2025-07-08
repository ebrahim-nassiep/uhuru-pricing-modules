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

import java.time.LocalDateTime;
import java.util.List;

/**
 * Pricing category for organizing different types of pricing items
 */
@Entity
@Table(name = "pricing_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"id"})
public class PricingCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_name", nullable = false, length = 100, unique = true)
    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must not exceed 100 characters")
    private String categoryName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category_type", nullable = false, length = 50)
    @NotNull(message = "Category type is required")
    private PricingItemType categoryType;

    @Column(name = "default_currency", nullable = false, length = 3)
    @NotBlank(message = "Default currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    @Builder.Default
    private String defaultCurrency = "USD";

    @Column(name = "allows_custom_rates", nullable = false)
    @Builder.Default
    private Boolean allowsCustomRates = true;

    @Column(name = "requires_approval", nullable = false)
    @Builder.Default
    private Boolean requiresApproval = false;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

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

    // Relationships
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StaffPricing> staffPricings;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<VehiclePricing> vehiclePricings;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ProductPricing> productPricings;

    /**
     * Enum for pricing item types
     */
    public enum PricingItemType {
        STAFF("Staff/Labor"),
        VEHICLE("Vehicle/Transport"),
        PRODUCT("Product/Service"),
        SERVICE("Service"),
        ACCOMMODATION("Accommodation"),
        EQUIPMENT("Equipment/Tools");

        private final String displayName;

        PricingItemType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Pre-persist callback to set default values
     */
    @PrePersist
    protected void onCreate() {
        if (defaultCurrency == null || defaultCurrency.trim().isEmpty()) {
            defaultCurrency = "USD";
        }
        if (allowsCustomRates == null) {
            allowsCustomRates = true;
        }
        if (requiresApproval == null) {
            requiresApproval = false;
        }
        if (active == null) {
            active = true;
        }
    }

    /**
     * Check if this category is currently active
     * @return true if active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    /**
     * Get the total number of pricing items in this category
     * @return count of all pricing items
     */
    public int getTotalPricingItems() {
        int count = 0;
        if (staffPricings != null) count += staffPricings.size();
        if (vehiclePricings != null) count += vehiclePricings.size();
        if (productPricings != null) count += productPricings.size();
        return count;
    }

    /**
     * Check if custom rates are allowed for this category
     * @return true if custom rates are allowed
     */
    public boolean allowsCustomRates() {
        return Boolean.TRUE.equals(allowsCustomRates);
    }

    /**
     * Check if pricing changes require approval
     * @return true if approval is required
     */
    public boolean requiresApproval() {
        return Boolean.TRUE.equals(requiresApproval);
    }
}