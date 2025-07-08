package com.uhuru.pricing.repository;

import com.uhuru.pricing.entity.PricingCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for PricingCategory entities
 */
@Repository
public interface PricingCategoryRepository extends JpaRepository<PricingCategory, Long> {

    /**
     * Find category by name (case-insensitive)
     * @param categoryName name of the category
     * @return category if found
     */
    @Query("SELECT pc FROM PricingCategory pc WHERE LOWER(pc.categoryName) = LOWER(:categoryName)")
    Optional<PricingCategory> findByCategoryNameIgnoreCase(@Param("categoryName") String categoryName);

    /**
     * Find all active categories
     * @return list of active categories
     */
    List<PricingCategory> findByActiveTrue();

    /**
     * Find categories by type
     * @param categoryType type of category
     * @return list of categories of specific type
     */
    List<PricingCategory> findByCategoryType(PricingCategory.PricingItemType categoryType);

    /**
     * Find active categories by type
     * @param categoryType type of category
     * @return list of active categories of specific type
     */
    List<PricingCategory> findByCategoryTypeAndActiveTrue(PricingCategory.PricingItemType categoryType);

    /**
     * Find categories by default currency
     * @param currency currency code
     * @return list of categories with specific default currency
     */
    List<PricingCategory> findByDefaultCurrency(String currency);

    /**
     * Find categories that allow custom rates
     * @return list of categories allowing custom rates
     */
    List<PricingCategory> findByAllowsCustomRatesTrue();

    /**
     * Find categories that require approval
     * @return list of categories requiring approval
     */
    List<PricingCategory> findByRequiresApprovalTrue();

    /**
     * Search categories by name or description (case-insensitive)
     * @param searchTerm search term
     * @return list of matching categories
     */
    @Query("SELECT pc FROM PricingCategory pc WHERE " +
           "LOWER(pc.categoryName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(pc.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<PricingCategory> searchByNameOrDescription(@Param("searchTerm") String searchTerm);

    /**
     * Find categories with no pricing items
     * @return list of empty categories
     */
    @Query("SELECT pc FROM PricingCategory pc WHERE " +
           "SIZE(pc.staffPricings) = 0 AND SIZE(pc.vehiclePricings) = 0 AND SIZE(pc.productPricings) = 0")
    List<PricingCategory> findEmptyCategories();

    /**
     * Count total pricing items in a category
     * @param categoryId category ID
     * @return total count of pricing items
     */
    @Query("SELECT " +
           "(SELECT COUNT(sp) FROM StaffPricing sp WHERE sp.category.id = :categoryId) + " +
           "(SELECT COUNT(vp) FROM VehiclePricing vp WHERE vp.category.id = :categoryId) + " +
           "(SELECT COUNT(pp) FROM ProductPricing pp WHERE pp.category.id = :categoryId)")
    Long countPricingItemsInCategory(@Param("categoryId") Long categoryId);

    /**
     * Find categories by currency and type
     * @param currency currency code
     * @param categoryType category type
     * @return list of matching categories
     */
    List<PricingCategory> findByDefaultCurrencyAndCategoryType(String currency, 
                                                               PricingCategory.PricingItemType categoryType);

    /**
     * Check if category name exists (excluding specific ID)
     * @param categoryName name to check
     * @param excludeId ID to exclude from check
     * @return true if name exists
     */
    @Query("SELECT COUNT(pc) > 0 FROM PricingCategory pc WHERE " +
           "LOWER(pc.categoryName) = LOWER(:categoryName) AND pc.id != :excludeId")
    boolean existsByCategoryNameIgnoreCaseAndIdNot(@Param("categoryName") String categoryName, 
                                                   @Param("excludeId") Long excludeId);

    /**
     * Find categories created by specific user
     * @param createdBy user who created the categories
     * @return list of categories created by user
     */
    List<PricingCategory> findByCreatedBy(String createdBy);

    /**
     * Find categories updated after specific date
     * @param fromDate cutoff date
     * @return list of recently updated categories
     */
    @Query("SELECT pc FROM PricingCategory pc WHERE pc.updatedAt >= :fromDate " +
           "ORDER BY pc.updatedAt DESC")
    List<PricingCategory> findRecentlyUpdated(@Param("fromDate") java.time.LocalDateTime fromDate);

    /**
     * Get category statistics
     * @return list of category statistics
     */
    @Query("SELECT pc.categoryType, COUNT(pc), " +
           "SUM(CASE WHEN pc.active = true THEN 1 ELSE 0 END) " +
           "FROM PricingCategory pc GROUP BY pc.categoryType")
    List<Object[]> getCategoryStatistics();

    /**
     * Find categories with specific configuration
     * @param allowsCustomRates whether category allows custom rates
     * @param requiresApproval whether category requires approval
     * @param active whether category is active
     * @return list of categories matching criteria
     */
    List<PricingCategory> findByAllowsCustomRatesAndRequiresApprovalAndActive(
            Boolean allowsCustomRates, Boolean requiresApproval, Boolean active);
}