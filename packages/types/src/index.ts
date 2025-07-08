/**
 * Uhuru Pricing & Rate Management Module - TypeScript Definitions
 * Comprehensive type definitions for enterprise pricing systems
 * Compatible with tourism, hospitality, equipment rental, and service industries
 */

// =================================================================
// Core Pricing Types
// =================================================================

/**
 * Supported pricing item types
 */
export type PricingItemType = 'STAFF' | 'VEHICLE' | 'PRODUCT' | 'SERVICE' | 'ACCOMMODATION' | 'EQUIPMENT';

/**
 * Pricing model types
 */
export type PricingModel = 'FIXED' | 'DYNAMIC' | 'TIERED' | 'NEGOTIABLE';

/**
 * Currency codes (ISO 4217)
 */
export type CurrencyCode = 'USD' | 'EUR' | 'GBP' | 'ZAR' | 'CAD' | 'AUD' | 'JPY' | 'CHF' | 'CNY' | string;

/**
 * Skill or quality levels
 */
export type QualityLevel = 'TRAINEE' | 'STANDARD' | 'EXPERIENCED' | 'EXPERT' | 'SPECIALIST';

/**
 * Condition types for equipment/vehicles
 */
export type ConditionType = 'ECONOMY' | 'STANDARD' | 'PREMIUM' | 'LUXURY';

// =================================================================
// Base Pricing Interface
// =================================================================

/**
 * Base interface for all pricing entities
 */
export interface BasePricing {
  id?: number;
  effectiveDate: string;
  endDate?: string;
  currencyCode: CurrencyCode;
  isActive: boolean;
  notes?: string;
  createdAt?: string;
  updatedAt?: string;
  createdBy?: string;
  updatedBy?: string;
  version?: number;
}

// =================================================================
// Staff Pricing
// =================================================================

/**
 * Staff pricing configuration
 */
export interface StaffPricing extends BasePricing {
  staffId?: number;
  staffRole: string;
  categoryId?: number;
  
  // Time-based rates
  hourlyRate?: number;
  dailyRate?: number;
  weeklyRate?: number;
  monthlyRate?: number;
  
  // Premium rates
  overtimeRate?: number;
  weekendRate?: number;
  holidayRate?: number;
  nightRate?: number;
  
  // Rate multipliers
  overtimeMultiplier?: number;
  weekendMultiplier?: number;
  holidayMultiplier?: number;
  
  // Metadata
  skillLevel?: QualityLevel;
  minimumHours?: number;
}

/**
 * Request for creating staff pricing
 */
export interface CreateStaffPricingRequest {
  staffId?: number;
  staffRole: string;
  categoryId?: number;
  hourlyRate?: number;
  dailyRate?: number;
  weeklyRate?: number;
  monthlyRate?: number;
  overtimeRate?: number;
  weekendRate?: number;
  holidayRate?: number;
  nightRate?: number;
  overtimeMultiplier?: number;
  weekendMultiplier?: number;
  holidayMultiplier?: number;
  currencyCode: CurrencyCode;
  effectiveDate: string;
  endDate?: string;
  skillLevel?: QualityLevel;
  minimumHours?: number;
  notes?: string;
}

/**
 * Request for updating staff pricing
 */
export interface UpdateStaffPricingRequest extends Partial<CreateStaffPricingRequest> {
  id: number;
}

// =================================================================
// Vehicle Pricing
// =================================================================

/**
 * Vehicle pricing configuration
 */
export interface VehiclePricing extends BasePricing {
  vehicleId?: number;
  vehicleType: string;
  categoryId?: number;
  
  // Base pricing
  basePrice?: number;
  
  // Time-based rates
  perHourRate?: number;
  dailyRate?: number;
  weeklyRate?: number;
  monthlyRate?: number;
  
  // Distance-based rates
  perKmRate?: number;
  perMileRate?: number;
  
  // Additional charges
  fuelSurcharge?: number;
  insuranceRate?: number;
  cleaningFee?: number;
  deliveryFee?: number;
  
  // Capacity and limits
  maxCapacity?: number;
  freeKmAllowance?: number;
  minimumRentalHours?: number;
  
  // Metadata
  conditionType?: ConditionType;
  requiresDeposit?: boolean;
  depositAmount?: number;
}

/**
 * Request for creating vehicle pricing
 */
export interface CreateVehiclePricingRequest {
  vehicleId?: number;
  vehicleType: string;
  categoryId?: number;
  basePrice?: number;
  perHourRate?: number;
  dailyRate?: number;
  weeklyRate?: number;
  monthlyRate?: number;
  perKmRate?: number;
  perMileRate?: number;
  fuelSurcharge?: number;
  insuranceRate?: number;
  cleaningFee?: number;
  deliveryFee?: number;
  maxCapacity?: number;
  freeKmAllowance?: number;
  minimumRentalHours?: number;
  currencyCode: CurrencyCode;
  effectiveDate: string;
  endDate?: string;
  conditionType?: ConditionType;
  requiresDeposit?: boolean;
  depositAmount?: number;
  notes?: string;
}

/**
 * Request for updating vehicle pricing
 */
export interface UpdateVehiclePricingRequest extends Partial<CreateVehiclePricingRequest> {
  id: number;
}

// =================================================================
// Product Pricing
// =================================================================

/**
 * Product pricing configuration with tiered pricing support
 */
export interface ProductPricing extends BasePricing {
  productId: number;
  productType: string;
  categoryId?: number;
  
  // Base pricing
  basePrice: number;
  
  // Capacity-based pricing
  pricePerPerson?: number;
  groupRate?: number;
  minimumCharge?: number;
  maximumCapacity?: number;
  
  // Tiered pricing (for capacity-based pricing)
  price1Pax?: number;
  price2Pax?: number;
  price3Pax?: number;
  price4Pax?: number;
  price5Pax?: number;
  price6Pax?: number;
  price7Pax?: number;
  price8Pax?: number;
  price9Pax?: number;
  price10Pax?: number;
  price11Pax?: number;
  price12Pax?: number;
  price13Pax?: number;
  price14Pax?: number;
  price15Pax?: number;
  price16Pax?: number;
  
  // Bulk pricing
  bulkDiscountThreshold?: number;
  bulkDiscountPercentage?: number;
  bulkDiscountAmount?: number;
  
  // Time-based modifiers
  seasonalMultiplier?: number;
  weekendMultiplier?: number;
  holidayMultiplier?: number;
  peakHourMultiplier?: number;
  
  // Pricing rules
  allowsDiscounts?: boolean;
  markupPercentage?: number;
  commissionPercentage?: number;
  
  // Metadata
  pricingModel: PricingModel;
  taxInclusive?: boolean;
  requiresQuote?: boolean;
}

/**
 * Request for creating product pricing
 */
export interface CreateProductPricingRequest {
  productId: number;
  productType: string;
  categoryId?: number;
  basePrice: number;
  pricePerPerson?: number;
  groupRate?: number;
  minimumCharge?: number;
  maximumCapacity?: number;
  price1Pax?: number;
  price2Pax?: number;
  price3Pax?: number;
  price4Pax?: number;
  price5Pax?: number;
  price6Pax?: number;
  price7Pax?: number;
  price8Pax?: number;
  price9Pax?: number;
  price10Pax?: number;
  price11Pax?: number;
  price12Pax?: number;
  price13Pax?: number;
  price14Pax?: number;
  price15Pax?: number;
  price16Pax?: number;
  bulkDiscountThreshold?: number;
  bulkDiscountPercentage?: number;
  bulkDiscountAmount?: number;
  seasonalMultiplier?: number;
  weekendMultiplier?: number;
  holidayMultiplier?: number;
  peakHourMultiplier?: number;
  allowsDiscounts?: boolean;
  markupPercentage?: number;
  commissionPercentage?: number;
  currencyCode: CurrencyCode;
  effectiveDate: string;
  endDate?: string;
  pricingModel: PricingModel;
  taxInclusive?: boolean;
  requiresQuote?: boolean;
  notes?: string;
}

/**
 * Request for updating product pricing
 */
export interface UpdateProductPricingRequest extends Partial<CreateProductPricingRequest> {
  id: number;
}

// =================================================================
// Pricing Categories
// =================================================================

/**
 * Pricing category for organizing pricing items
 */
export interface PricingCategory {
  id?: number;
  categoryName: string;
  description?: string;
  categoryType: PricingItemType;
  defaultCurrency: CurrencyCode;
  allowsCustomRates?: boolean;
  requiresApproval?: boolean;
  active?: boolean;
  createdAt?: string;
  updatedAt?: string;
  createdBy?: string;
  updatedBy?: string;
}

/**
 * Request for creating pricing category
 */
export interface CreatePricingCategoryRequest {
  categoryName: string;
  description?: string;
  categoryType: PricingItemType;
  defaultCurrency: CurrencyCode;
  allowsCustomRates?: boolean;
  requiresApproval?: boolean;
  active?: boolean;
}

/**
 * Request for updating pricing category
 */
export interface UpdatePricingCategoryRequest extends Partial<CreatePricingCategoryRequest> {
  id: number;
}

// =================================================================
// Currency Management
// =================================================================

/**
 * Currency exchange rate
 */
export interface CurrencyRate {
  id?: number;
  fromCurrency: CurrencyCode;
  toCurrency: CurrencyCode;
  exchangeRate: number;
  rateDate: string;
  source?: string;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
  createdBy?: string;
  updatedBy?: string;
}

/**
 * Currency conversion request
 */
export interface CurrencyConversionRequest {
  fromCurrency: CurrencyCode;
  toCurrency: CurrencyCode;
  amount: number;
  rateDate?: string;
}

/**
 * Currency conversion result
 */
export interface CurrencyConversionResult {
  fromCurrency: CurrencyCode;
  toCurrency: CurrencyCode;
  originalAmount: number;
  convertedAmount: number;
  exchangeRate: number;
  rateDate: string;
  conversionDate: string;
}

// =================================================================
// Pricing Rules Engine
// =================================================================

/**
 * Pricing rule types
 */
export type PricingRuleType = 
  | 'DISCOUNT' 
  | 'SURCHARGE' 
  | 'SEASONAL' 
  | 'EARLY_BIRD' 
  | 'LAST_MINUTE' 
  | 'GROUP' 
  | 'LOYALTY' 
  | 'PROMOTIONAL';

/**
 * Pricing rule action types
 */
export type PricingRuleActionType = 
  | 'PERCENTAGE' 
  | 'FIXED_AMOUNT' 
  | 'MULTIPLIER' 
  | 'REPLACE_PRICE';

/**
 * Pricing rule condition types
 */
export type PricingRuleConditionType = 
  | 'DATE_RANGE' 
  | 'TIME_RANGE' 
  | 'QUANTITY' 
  | 'AMOUNT' 
  | 'CUSTOMER_TYPE' 
  | 'PRODUCT_TYPE' 
  | 'LOCATION' 
  | 'DURATION';

/**
 * Pricing rule condition operators
 */
export type PricingRuleOperator = 
  | '=' 
  | '!=' 
  | '>' 
  | '>=' 
  | '<' 
  | '<=' 
  | 'IN' 
  | 'NOT_IN' 
  | 'BETWEEN' 
  | 'LIKE';

/**
 * Pricing rule condition
 */
export interface PricingRuleCondition {
  id?: number;
  pricingRuleId: number;
  conditionType: PricingRuleConditionType;
  conditionField: string;
  conditionOperator: PricingRuleOperator;
  conditionValue: string;
  logicalOperator?: 'AND' | 'OR';
  conditionGroup?: number;
  createdAt?: string;
  createdBy?: string;
}

/**
 * Pricing rule
 */
export interface PricingRule {
  id?: number;
  ruleName: string;
  description?: string;
  ruleCode?: string;
  ruleType: PricingRuleType;
  actionType: PricingRuleActionType;
  ruleValue: number;
  maximumDiscount?: number;
  minimumCharge?: number;
  appliesTo: PricingItemType | 'ALL';
  categoryFilter?: string; // JSON array of category IDs
  productFilter?: string; // JSON array of product IDs
  effectiveDate: string;
  expiryDate?: string;
  validDaysOfWeek?: string; // 1=Monday, 7=Sunday
  validTimeStart?: string;
  validTimeEnd?: string;
  priority: number;
  isCombinablе?: boolean;
  isActive: boolean;
  autoApply?: boolean;
  maxUsesTotal?: number;
  maxUsesPerCustomer?: number;
  currentUses?: number;
  customerType?: string;
  minimumOrderValue?: number;
  loyaltyTier?: string;
  conditions?: PricingRuleCondition[];
  createdAt?: string;
  updatedAt?: string;
  createdBy?: string;
  updatedBy?: string;
}

/**
 * Request for creating pricing rule
 */
export interface CreatePricingRuleRequest {
  ruleName: string;
  description?: string;
  ruleCode?: string;
  ruleType: PricingRuleType;
  actionType: PricingRuleActionType;
  ruleValue: number;
  maximumDiscount?: number;
  minimumCharge?: number;
  appliesTo: PricingItemType | 'ALL';
  categoryFilter?: string;
  productFilter?: string;
  effectiveDate: string;
  expiryDate?: string;
  validDaysOfWeek?: string;
  validTimeStart?: string;
  validTimeEnd?: string;
  priority: number;
  isCombinable?: boolean;
  isActive: boolean;
  autoApply?: boolean;
  maxUsesTotal?: number;
  maxUsesPerCustomer?: number;
  customerType?: string;
  minimumOrderValue?: number;
  loyaltyTier?: string;
  conditions?: Omit<PricingRuleCondition, 'id' | 'pricingRuleId' | 'createdAt' | 'createdBy'>[];
}

/**
 * Request for updating pricing rule
 */
export interface UpdatePricingRuleRequest extends Partial<CreatePricingRuleRequest> {
  id: number;
}

// =================================================================
// Price Calculation
// =================================================================

/**
 * Price calculation request
 */
export interface PriceCalculationRequest {
  itemType: PricingItemType;
  itemId: number;
  
  // Quantity and capacity
  quantity?: number;
  participants?: number;
  
  // Time-based parameters
  duration?: number; // in hours
  startDate?: string;
  endDate?: string;
  startTime?: string;
  endTime?: string;
  
  // Distance-based parameters (for vehicles)
  distance?: number; // in km or miles
  distanceUnit?: 'KM' | 'MILE';
  
  // Location parameters
  locationId?: number;
  pickupLocationId?: number;
  dropoffLocationId?: number;
  
  // Customer parameters
  customerId?: number;
  customerType?: string;
  loyaltyTier?: string;
  
  // Pricing options
  currency?: CurrencyCode;
  applyBusinessRules?: boolean;
  includeDiscounts?: boolean;
  includeTaxes?: boolean;
  
  // Rule overrides
  excludeRules?: number[]; // Rule IDs to exclude
  includeRules?: number[]; // Rule IDs to force include
  customDiscountPercentage?: number;
  
  // Additional parameters
  additionalData?: Record<string, any>;
}

/**
 * Price calculation result
 */
export interface PriceCalculationResult {
  // Basic pricing
  basePrice: number;
  quantity: number;
  subtotal: number;
  
  // Applied modifiers
  appliedRules: AppliedPricingRule[];
  discountAmount: number;
  surchargeAmount: number;
  taxAmount: number;
  
  // Final pricing
  totalAmount: number;
  currency: CurrencyCode;
  
  // Breakdown
  breakdown: PriceBreakdownItem[];
  
  // Calculation metadata
  calculationDate: string;
  effectiveDate: string;
  expiresAt?: string;
  calculationId?: string;
  
  // Additional information
  warnings?: string[];
  notes?: string[];
}

/**
 * Applied pricing rule
 */
export interface AppliedPricingRule {
  ruleId: number;
  ruleName: string;
  ruleType: PricingRuleType;
  actionType: PricingRuleActionType;
  ruleValue: number;
  appliedAmount: number;
  description?: string;
}

/**
 * Price breakdown item
 */
export interface PriceBreakdownItem {
  itemName: string;
  itemType: 'BASE' | 'DISCOUNT' | 'SURCHARGE' | 'TAX' | 'FEE';
  description?: string;
  quantity?: number;
  unitPrice?: number;
  amount: number;
  currency: CurrencyCode;
  ruleId?: number;
}

// =================================================================
// Price Quotes
// =================================================================

/**
 * Quote status types
 */
export type QuoteStatus = 'DRAFT' | 'SENT' | 'ACCEPTED' | 'REJECTED' | 'EXPIRED' | 'CONVERTED';

/**
 * Quote types
 */
export type QuoteType = 'STANDARD' | 'CUSTOM' | 'PACKAGE' | 'BULK';

/**
 * Price quote
 */
export interface PriceQuote {
  id?: number;
  quoteNumber: string;
  quoteReference?: string;
  quoteDate: string;
  validUntil?: string;
  status: QuoteStatus;
  
  // Customer information
  customerId?: number;
  customerName?: string;
  customerEmail?: string;
  customerPhone?: string;
  
  // Pricing summary
  subtotal: number;
  discountAmount: number;
  taxAmount: number;
  totalAmount: number;
  currency: CurrencyCode;
  
  // Quote metadata
  quoteType: QuoteType;
  paymentTerms?: string;
  specialConditions?: string;
  internalNotes?: string;
  
  // Quote items
  items: PriceQuoteItem[];
  
  // Conversion tracking
  convertedAt?: string;
  bookingReference?: string;
  
  // Audit fields
  createdAt?: string;
  updatedAt?: string;
  createdBy?: string;
  updatedBy?: string;
  version?: number;
}

/**
 * Price quote item
 */
export interface PriceQuoteItem {
  id?: number;
  quoteId?: number;
  
  // Item details
  itemType: PricingItemType;
  itemId?: number;
  itemName: string;
  itemDescription?: string;
  
  // Quantity and pricing
  quantity: number;
  unitPrice: number;
  lineTotal: number;
  
  // Time-based details
  durationHours?: number;
  serviceDate?: string;
  startTime?: string;
  endTime?: string;
  
  // Additional details
  participants?: number;
  distanceKm?: number;
  specialRequirements?: string;
  
  // Pricing rules applied
  appliedRules?: string; // JSON array of rule IDs
  discountAmount?: number;
  discountReason?: string;
  
  // Line item metadata
  isOptional?: boolean;
  displayOrder?: number;
  taxRate?: number;
  taxAmount?: number;
  
  // Audit fields
  createdAt?: string;
  updatedAt?: string;
  createdBy?: string;
}

/**
 * Request for creating price quote
 */
export interface CreatePriceQuoteRequest {
  quoteReference?: string;
  validUntil?: string;
  status?: QuoteStatus;
  customerId?: number;
  customerName?: string;
  customerEmail?: string;
  customerPhone?: string;
  currency: CurrencyCode;
  quoteType?: QuoteType;
  paymentTerms?: string;
  specialConditions?: string;
  internalNotes?: string;
  items: Omit<PriceQuoteItem, 'id' | 'quoteId' | 'createdAt' | 'updatedAt' | 'createdBy'>[];
}

/**
 * Request for updating price quote
 */
export interface UpdatePriceQuoteRequest extends Partial<CreatePriceQuoteRequest> {
  id: number;
}

// =================================================================
// API Responses
// =================================================================

/**
 * Paginated response
 */
export interface PaginatedResponse<T> {
  items: T[];
  total: number;
  page: number;
  limit: number;
  totalPages: number;
  hasNext: boolean;
  hasPrev: boolean;
}

/**
 * API Error response
 */
export interface ApiError {
  message: string;
  code?: string;
  status?: number;
  details?: Record<string, any>;
  timestamp?: string;
}

/**
 * Success response
 */
export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  error?: ApiError;
  metadata?: Record<string, any>;
}

// =================================================================
// Filter and Search Types
// =================================================================

/**
 * Pricing filters
 */
export interface PricingFilters {
  itemType?: PricingItemType;
  categoryId?: number;
  currency?: CurrencyCode;
  isActive?: boolean;
  effectiveDate?: string;
  endDate?: string;
  minPrice?: number;
  maxPrice?: number;
  skillLevel?: QualityLevel;
  conditionType?: ConditionType;
  pricingModel?: PricingModel;
  search?: string;
}

/**
 * Pagination options
 */
export interface PaginationOptions {
  page?: number;
  limit?: number;
  sortBy?: string;
  sortOrder?: 'asc' | 'desc';
}

/**
 * Search request
 */
export interface PricingSearchRequest extends PricingFilters, PaginationOptions {}

// =================================================================
// Statistics and Analytics
// =================================================================

/**
 * Pricing statistics
 */
export interface PricingStatistics {
  totalPricingItems: number;
  activePricingItems: number;
  inactivePricingItems: number;
  pricingByType: Record<PricingItemType, number>;
  pricingByCurrency: Record<CurrencyCode, number>;
  averagePrice: number;
  priceRange: {
    min: number;
    max: number;
  };
  topCategories: Array<{
    categoryId: number;
    categoryName: string;
    count: number;
  }>;
  recentQuotes: number;
  conversionRate: number;
}

// =================================================================
// Integration Types
// =================================================================

/**
 * External system integration
 */
export interface ExternalSystemConfig {
  systemType: 'ERP' | 'CRM' | 'PAYMENT_GATEWAY' | 'ACCOUNTING' | 'INVENTORY';
  systemName: string;
  apiEndpoint: string;
  apiKey?: string;
  isActive: boolean;
  syncFrequency?: 'REAL_TIME' | 'HOURLY' | 'DAILY' | 'WEEKLY';
  lastSync?: string;
  mappingConfig?: Record<string, any>;
}

/**
 * Webhook configuration
 */
export interface WebhookConfig {
  id?: number;
  eventType: 'PRICE_UPDATED' | 'QUOTE_CREATED' | 'RULE_APPLIED' | 'CALCULATION_COMPLETED';
  url: string;
  secret?: string;
  isActive: boolean;
  retryAttempts?: number;
  timeout?: number;
  headers?: Record<string, string>;
}

// =================================================================
// Export All Types
// =================================================================

export type {
  // Core types
  PricingItemType,
  PricingModel,
  CurrencyCode,
  QualityLevel,
  ConditionType,
  
  // Pricing entities
  BasePricing,
  StaffPricing,
  VehiclePricing,
  ProductPricing,
  PricingCategory,
  
  // Currency management
  CurrencyRate,
  CurrencyConversionRequest,
  CurrencyConversionResult,
  
  // Rules engine
  PricingRuleType,
  PricingRuleActionType,
  PricingRuleConditionType,
  PricingRuleOperator,
  PricingRule,
  PricingRuleCondition,
  
  // Price calculation
  PriceCalculationRequest,
  PriceCalculationResult,
  AppliedPricingRule,
  PriceBreakdownItem,
  
  // Quotes
  QuoteStatus,
  QuoteType,
  PriceQuote,
  PriceQuoteItem,
  
  // Requests
  CreateStaffPricingRequest,
  UpdateStaffPricingRequest,
  CreateVehiclePricingRequest,
  UpdateVehiclePricingRequest,
  CreateProductPricingRequest,
  UpdateProductPricingRequest,
  CreatePricingCategoryRequest,
  UpdatePricingCategoryRequest,
  CreatePricingRuleRequest,
  UpdatePricingRuleRequest,
  CreatePriceQuoteRequest,
  UpdatePriceQuoteRequest,
  
  // API responses
  PaginatedResponse,
  ApiError,
  ApiResponse,
  
  // Filters and search
  PricingFilters,
  PaginationOptions,
  PricingSearchRequest,
  
  // Statistics
  PricingStatistics,
  
  // Integration
  ExternalSystemConfig,
  WebhookConfig
};