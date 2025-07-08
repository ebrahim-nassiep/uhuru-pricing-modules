package com.uhuru.pricing.repository;

import com.uhuru.pricing.entity.StaffPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for StaffPricing entities
 */
@Repository
public interface StaffPricingRepository extends JpaRepository<StaffPricing, Long> {

    /**
     * Find current active pricing for specific staff member
     * @param staffId staff ID
     * @param currentDate current date
     * @return current active pricing
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.staffId = :staffId " +
           "AND sp.isActive = true AND sp.effectiveDate <= :currentDate " +
           "AND (sp.endDate IS NULL OR sp.endDate >= :currentDate) " +
           "ORDER BY sp.effectiveDate DESC")
    Optional<StaffPricing> findCurrentPricingByStaffId(@Param("staffId") Long staffId,
                                                       @Param("currentDate") LocalDate currentDate);

    /**
     * Find active pricing by staff role
     * @param staffRole role name
     * @param currentDate current date
     * @return list of active pricing for role
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.staffRole = :staffRole " +
           "AND sp.isActive = true AND sp.effectiveDate <= :currentDate " +
           "AND (sp.endDate IS NULL OR sp.endDate >= :currentDate)")
    List<StaffPricing> findActiveByStaffRole(@Param("staffRole") String staffRole,
                                             @Param("currentDate") LocalDate currentDate);

    /**
     * Find pricing by category
     * @param categoryId category ID
     * @return list of pricing in category
     */
    List<StaffPricing> findByCategoryId(Long categoryId);

    /**
     * Find active pricing by category
     * @param categoryId category ID
     * @param currentDate current date
     * @return list of active pricing in category
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.category.id = :categoryId " +
           "AND sp.isActive = true AND sp.effectiveDate <= :currentDate " +
           "AND (sp.endDate IS NULL OR sp.endDate >= :currentDate)")
    List<StaffPricing> findActiveByCategoryId(@Param("categoryId") Long categoryId,
                                              @Param("currentDate") LocalDate currentDate);

    /**
     * Find pricing by skill level
     * @param skillLevel skill level
     * @return list of pricing for skill level
     */
    List<StaffPricing> findBySkillLevel(StaffPricing.QualityLevel skillLevel);

    /**
     * Find pricing by currency
     * @param currencyCode currency code
     * @return list of pricing in currency
     */
    List<StaffPricing> findByCurrencyCode(String currencyCode);

    /**
     * Find pricing within rate range
     * @param minRate minimum hourly rate
     * @param maxRate maximum hourly rate
     * @return list of pricing within range
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.hourlyRate BETWEEN :minRate AND :maxRate")
    List<StaffPricing> findByHourlyRateRange(@Param("minRate") BigDecimal minRate,
                                             @Param("maxRate") BigDecimal maxRate);

    /**
     * Find pricing effective on specific date
     * @param effectiveDate specific date
     * @return list of pricing effective on date
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.effectiveDate <= :effectiveDate " +
           "AND (sp.endDate IS NULL OR sp.endDate >= :effectiveDate)")
    List<StaffPricing> findEffectiveOnDate(@Param("effectiveDate") LocalDate effectiveDate);

    /**
     * Find expired pricing
     * @param currentDate current date
     * @return list of expired pricing
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.endDate < :currentDate")
    List<StaffPricing> findExpiredPricing(@Param("currentDate") LocalDate currentDate);

    /**
     * Find pricing by staff role and skill level
     * @param staffRole staff role
     * @param skillLevel skill level
     * @param currentDate current date
     * @return list of matching pricing
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.staffRole = :staffRole " +
           "AND sp.skillLevel = :skillLevel AND sp.isActive = true " +
           "AND sp.effectiveDate <= :currentDate " +
           "AND (sp.endDate IS NULL OR sp.endDate >= :currentDate)")
    List<StaffPricing> findByRoleAndSkillLevel(@Param("staffRole") String staffRole,
                                               @Param("skillLevel") StaffPricing.QualityLevel skillLevel,
                                               @Param("currentDate") LocalDate currentDate);

    /**
     * Find all pricing for staff member (including historical)
     * @param staffId staff ID
     * @return list of all pricing for staff
     */
    List<StaffPricing> findByStaffIdOrderByEffectiveDateDesc(Long staffId);

    /**
     * Find pricing by created user
     * @param createdBy user who created pricing
     * @return list of pricing created by user
     */
    List<StaffPricing> findByCreatedBy(String createdBy);

    /**
     * Search pricing by role name (case-insensitive)
     * @param rolePattern role pattern to search
     * @return list of matching pricing
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE LOWER(sp.staffRole) LIKE LOWER(CONCAT('%', :rolePattern, '%'))")
    List<StaffPricing> searchByStaffRole(@Param("rolePattern") String rolePattern);

    /**
     * Find highest and lowest rates by role
     * @param staffRole staff role
     * @return array with [min_rate, max_rate]
     */
    @Query("SELECT MIN(sp.hourlyRate), MAX(sp.hourlyRate) FROM StaffPricing sp " +
           "WHERE sp.staffRole = :staffRole AND sp.isActive = true AND sp.hourlyRate IS NOT NULL")
    Object[] findRateRangeByRole(@Param("staffRole") String staffRole);

    /**
     * Count active pricing by role
     * @param staffRole staff role
     * @param currentDate current date
     * @return count of active pricing
     */
    @Query("SELECT COUNT(sp) FROM StaffPricing sp WHERE sp.staffRole = :staffRole " +
           "AND sp.isActive = true AND sp.effectiveDate <= :currentDate " +
           "AND (sp.endDate IS NULL OR sp.endDate >= :currentDate)")
    long countActiveByRole(@Param("staffRole") String staffRole, @Param("currentDate") LocalDate currentDate);

    /**
     * Find pricing requiring update (no end date and old effective date)
     * @param daysOld threshold for old pricing
     * @return list of pricing that may need updating
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.endDate IS NULL " +
           "AND sp.effectiveDate < :cutoffDate AND sp.isActive = true")
    List<StaffPricing> findPricingRequiringUpdate(@Param("cutoffDate") LocalDate cutoffDate);

    /**
     * Find average rates by role
     * @param staffRole staff role
     * @return average hourly rate
     */
    @Query("SELECT AVG(sp.hourlyRate) FROM StaffPricing sp WHERE sp.staffRole = :staffRole " +
           "AND sp.isActive = true AND sp.hourlyRate IS NOT NULL")
    Optional<BigDecimal> findAverageRateByRole(@Param("staffRole") String staffRole);

    /**
     * Find pricing with overlapping date ranges for same staff
     * @param staffId staff ID
     * @param effectiveDate new effective date
     * @param endDate new end date (can be null)
     * @param excludeId pricing ID to exclude from check
     * @return list of overlapping pricing
     */
    @Query("SELECT sp FROM StaffPricing sp WHERE sp.staffId = :staffId " +
           "AND sp.id != :excludeId AND sp.isActive = true " +
           "AND ((sp.effectiveDate <= :effectiveDate AND (sp.endDate IS NULL OR sp.endDate >= :effectiveDate)) " +
           "OR (sp.effectiveDate <= :endDate AND (sp.endDate IS NULL OR sp.endDate >= :endDate)) " +
           "OR (sp.effectiveDate >= :effectiveDate AND (sp.endDate IS NULL OR sp.endDate <= :endDate)))")
    List<StaffPricing> findOverlappingPricing(@Param("staffId") Long staffId,
                                              @Param("effectiveDate") LocalDate effectiveDate,
                                              @Param("endDate") LocalDate endDate,
                                              @Param("excludeId") Long excludeId);

    /**
     * Get pricing statistics by currency
     * @return list of [currency, count, avg_rate, min_rate, max_rate]
     */
    @Query("SELECT sp.currencyCode, COUNT(sp), AVG(sp.hourlyRate), MIN(sp.hourlyRate), MAX(sp.hourlyRate) " +
           "FROM StaffPricing sp WHERE sp.isActive = true AND sp.hourlyRate IS NOT NULL " +
           "GROUP BY sp.currencyCode")
    List<Object[]> getPricingStatisticsByCurrency();
}