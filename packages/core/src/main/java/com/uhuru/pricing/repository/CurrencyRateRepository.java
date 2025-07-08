package com.uhuru.pricing.repository;

import com.uhuru.pricing.entity.CurrencyRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for CurrencyRate entities
 */
@Repository
public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    /**
     * Find the most recent active exchange rate between two currencies
     * @param fromCurrency source currency
     * @param toCurrency target currency
     * @return latest active exchange rate
     */
    @Query("SELECT cr FROM CurrencyRate cr WHERE cr.fromCurrency = :fromCurrency " +
           "AND cr.toCurrency = :toCurrency AND cr.isActive = true " +
           "ORDER BY cr.rateDate DESC")
    Optional<CurrencyRate> findLatestRateByCurrencies(@Param("fromCurrency") String fromCurrency,
                                                      @Param("toCurrency") String toCurrency);

    /**
     * Find exchange rate for specific currencies on a specific date
     * @param fromCurrency source currency
     * @param toCurrency target currency
     * @param rateDate specific date
     * @return exchange rate for the date
     */
    Optional<CurrencyRate> findByFromCurrencyAndToCurrencyAndRateDate(String fromCurrency,
                                                                      String toCurrency,
                                                                      LocalDate rateDate);

    /**
     * Find all active rates for a base currency
     * @param baseCurrency base currency code
     * @return list of active rates from base currency
     */
    @Query("SELECT cr FROM CurrencyRate cr WHERE cr.fromCurrency = :baseCurrency " +
           "AND cr.isActive = true ORDER BY cr.toCurrency, cr.rateDate DESC")
    List<CurrencyRate> findActiveRatesFromCurrency(@Param("baseCurrency") String baseCurrency);

    /**
     * Find all active rates to a target currency
     * @param targetCurrency target currency code
     * @return list of active rates to target currency
     */
    @Query("SELECT cr FROM CurrencyRate cr WHERE cr.toCurrency = :targetCurrency " +
           "AND cr.isActive = true ORDER BY cr.fromCurrency, cr.rateDate DESC")
    List<CurrencyRate> findActiveRatesToCurrency(@Param("targetCurrency") String targetCurrency);

    /**
     * Find rates within a date range
     * @param fromCurrency source currency
     * @param toCurrency target currency
     * @param startDate start date
     * @param endDate end date
     * @return list of rates within date range
     */
    @Query("SELECT cr FROM CurrencyRate cr WHERE cr.fromCurrency = :fromCurrency " +
           "AND cr.toCurrency = :toCurrency AND cr.rateDate BETWEEN :startDate AND :endDate " +
           "ORDER BY cr.rateDate DESC")
    List<CurrencyRate> findRatesInDateRange(@Param("fromCurrency") String fromCurrency,
                                            @Param("toCurrency") String toCurrency,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    /**
     * Find all unique currency pairs that have active rates
     * @return list of distinct currency pairs
     */
    @Query("SELECT DISTINCT CONCAT(cr.fromCurrency, '-', cr.toCurrency) FROM CurrencyRate cr " +
           "WHERE cr.isActive = true")
    List<String> findActiveCurrencyPairs();

    /**
     * Find rates by source (e.g., 'ECB', 'MANUAL')
     * @param source rate source
     * @param isActive whether to include only active rates
     * @return list of rates from specific source
     */
    List<CurrencyRate> findBySourceAndIsActive(String source, Boolean isActive);

    /**
     * Find rates updated after a specific date
     * @param updateDate cutoff date
     * @return list of rates updated after the date
     */
    @Query("SELECT cr FROM CurrencyRate cr WHERE cr.updatedAt >= :updateDate " +
           "ORDER BY cr.updatedAt DESC")
    List<CurrencyRate> findRatesUpdatedAfter(@Param("updateDate") LocalDate updateDate);

    /**
     * Find stale rates (older than specified days)
     * @param daysOld number of days to consider stale
     * @return list of stale rates
     */
    @Query("SELECT cr FROM CurrencyRate cr WHERE cr.rateDate < :cutoffDate " +
           "AND cr.isActive = true")
    List<CurrencyRate> findStaleRates(@Param("cutoffDate") LocalDate cutoffDate);

    /**
     * Count active rates for a currency pair
     * @param fromCurrency source currency
     * @param toCurrency target currency
     * @return count of active rates
     */
    long countByFromCurrencyAndToCurrencyAndIsActive(String fromCurrency, String toCurrency, Boolean isActive);

    /**
     * Check if rate exists for currency pair on specific date
     * @param fromCurrency source currency
     * @param toCurrency target currency
     * @param rateDate specific date
     * @return true if rate exists
     */
    boolean existsByFromCurrencyAndToCurrencyAndRateDate(String fromCurrency, String toCurrency, LocalDate rateDate);

    /**
     * Delete old inactive rates (for cleanup)
     * @param cutoffDate rates older than this date will be deleted
     * @return number of deleted records
     */
    @Query("DELETE FROM CurrencyRate cr WHERE cr.isActive = false " +
           "AND cr.rateDate < :cutoffDate")
    int deleteInactiveRatesOlderThan(@Param("cutoffDate") LocalDate cutoffDate);
}