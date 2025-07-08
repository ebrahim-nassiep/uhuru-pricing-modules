-- =================================================================
-- Uhuru Pricing & Rate Management System - Database Schema V1.0.0
-- =================================================================
-- Complete pricing management schema extracted from Uhuru Travel Platform
-- Designed for reuse across tourism, hospitality, equipment rental,
-- and professional service industries.
--
-- Features:
-- - Multi-tier pricing structures
-- - Time-based and capacity-based pricing
-- - Currency and tax management
-- - Business rules engine
-- - Commission and markup calculation
-- - Audit trail and version tracking
-- =================================================================

-- Drop tables if they exist (for clean re-deployment)
DROP TABLE IF EXISTS pricing_rule_conditions CASCADE;
DROP TABLE IF EXISTS pricing_rules CASCADE;
DROP TABLE IF EXISTS price_quotes CASCADE;
DROP TABLE IF EXISTS price_quote_items CASCADE;
DROP TABLE IF EXISTS product_pricing CASCADE;
DROP TABLE IF EXISTS vehicle_pricing CASCADE;
DROP TABLE IF EXISTS staff_pricing CASCADE;
DROP TABLE IF EXISTS pricing_categories CASCADE;
DROP TABLE IF EXISTS currency_rates CASCADE;

-- =================================================================
-- Currency Management
-- =================================================================
CREATE TABLE currency_rates (
    id BIGSERIAL PRIMARY KEY,
    
    -- Currency Information
    from_currency VARCHAR(3) NOT NULL,
    to_currency VARCHAR(3) NOT NULL,
    exchange_rate DECIMAL(15,8) NOT NULL CHECK (exchange_rate > 0),
    
    -- Rate Metadata
    rate_date DATE NOT NULL DEFAULT CURRENT_DATE,
    source VARCHAR(50) DEFAULT 'MANUAL',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    -- Constraints
    UNIQUE(from_currency, to_currency, rate_date)
);

-- =================================================================
-- Pricing Categories
-- =================================================================
CREATE TABLE pricing_categories (
    id BIGSERIAL PRIMARY KEY,
    
    -- Category Information
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    category_type VARCHAR(50) NOT NULL 
        CHECK (category_type IN ('STAFF', 'VEHICLE', 'PRODUCT', 'SERVICE', 'ACCOMMODATION', 'EQUIPMENT')),
    
    -- Default Settings
    default_currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    allows_custom_rates BOOLEAN NOT NULL DEFAULT TRUE,
    requires_approval BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Status
    active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- =================================================================
-- Staff Pricing Table
-- =================================================================
CREATE TABLE staff_pricing (
    id BIGSERIAL PRIMARY KEY,
    
    -- Staff Reference
    staff_id BIGINT, -- External reference to staff/user
    staff_role VARCHAR(50) NOT NULL,
    category_id BIGINT REFERENCES pricing_categories(id),
    
    -- Time-based Rates
    hourly_rate DECIMAL(15,2) CHECK (hourly_rate >= 0),
    daily_rate DECIMAL(15,2) CHECK (daily_rate >= 0),
    weekly_rate DECIMAL(15,2) CHECK (weekly_rate >= 0),
    monthly_rate DECIMAL(15,2) CHECK (monthly_rate >= 0),
    
    -- Premium Rates
    overtime_rate DECIMAL(15,2) CHECK (overtime_rate >= 0),
    weekend_rate DECIMAL(15,2) CHECK (weekend_rate >= 0),
    holiday_rate DECIMAL(15,2) CHECK (holiday_rate >= 0),
    night_rate DECIMAL(15,2) CHECK (night_rate >= 0),
    
    -- Rate Multipliers
    overtime_multiplier DECIMAL(5,2) DEFAULT 1.5,
    weekend_multiplier DECIMAL(5,2) DEFAULT 1.3,
    holiday_multiplier DECIMAL(5,2) DEFAULT 2.0,
    
    -- Currency and Validity
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    effective_date DATE NOT NULL DEFAULT CURRENT_DATE,
    end_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Metadata
    skill_level VARCHAR(20) DEFAULT 'STANDARD' 
        CHECK (skill_level IN ('TRAINEE', 'STANDARD', 'EXPERIENCED', 'EXPERT', 'SPECIALIST')),
    minimum_hours DECIMAL(5,2) DEFAULT 1.0,
    notes TEXT,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 1,
    
    -- Constraints
    CHECK (effective_date <= COALESCE(end_date, effective_date + INTERVAL '100 years'))
);

-- =================================================================
-- Vehicle Pricing Table
-- =================================================================
CREATE TABLE vehicle_pricing (
    id BIGSERIAL PRIMARY KEY,
    
    -- Vehicle Reference
    vehicle_id BIGINT, -- External reference to vehicle
    vehicle_type VARCHAR(50) NOT NULL,
    category_id BIGINT REFERENCES pricing_categories(id),
    
    -- Base Pricing
    base_price DECIMAL(15,2) CHECK (base_price >= 0),
    
    -- Time-based Rates
    per_hour_rate DECIMAL(15,2) CHECK (per_hour_rate >= 0),
    daily_rate DECIMAL(15,2) CHECK (daily_rate >= 0),
    weekly_rate DECIMAL(15,2) CHECK (weekly_rate >= 0),
    monthly_rate DECIMAL(15,2) CHECK (monthly_rate >= 0),
    
    -- Distance-based Rates
    per_km_rate DECIMAL(15,2) CHECK (per_km_rate >= 0),
    per_mile_rate DECIMAL(15,2) CHECK (per_mile_rate >= 0),
    
    -- Additional Charges
    fuel_surcharge DECIMAL(15,2) DEFAULT 0,
    insurance_rate DECIMAL(15,2) DEFAULT 0,
    cleaning_fee DECIMAL(15,2) DEFAULT 0,
    delivery_fee DECIMAL(15,2) DEFAULT 0,
    
    -- Capacity and Limits
    max_capacity INTEGER,
    free_km_allowance DECIMAL(10,2) DEFAULT 0,
    minimum_rental_hours DECIMAL(5,2) DEFAULT 1.0,
    
    -- Currency and Validity
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    effective_date DATE NOT NULL DEFAULT CURRENT_DATE,
    end_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Metadata
    condition_type VARCHAR(20) DEFAULT 'STANDARD'
        CHECK (condition_type IN ('ECONOMY', 'STANDARD', 'PREMIUM', 'LUXURY')),
    requires_deposit BOOLEAN DEFAULT TRUE,
    deposit_amount DECIMAL(15,2),
    notes TEXT,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 1,
    
    -- Constraints
    CHECK (effective_date <= COALESCE(end_date, effective_date + INTERVAL '100 years'))
);

-- =================================================================
-- Product Pricing Table
-- =================================================================
CREATE TABLE product_pricing (
    id BIGSERIAL PRIMARY KEY,
    
    -- Product Reference
    product_id BIGINT NOT NULL, -- External reference to product
    product_type VARCHAR(50) NOT NULL,
    category_id BIGINT REFERENCES pricing_categories(id),
    
    -- Base Pricing
    base_price DECIMAL(15,2) NOT NULL CHECK (base_price >= 0),
    
    -- Capacity-based Pricing
    price_per_person DECIMAL(15,2) CHECK (price_per_person >= 0),
    group_rate DECIMAL(15,2) CHECK (group_rate >= 0),
    minimum_charge DECIMAL(15,2) CHECK (minimum_charge >= 0),
    maximum_capacity INTEGER,
    
    -- Tiered Pricing (for capacity-based pricing)
    price_1_pax DECIMAL(15,2),
    price_2_pax DECIMAL(15,2),
    price_3_pax DECIMAL(15,2),
    price_4_pax DECIMAL(15,2),
    price_5_pax DECIMAL(15,2),
    price_6_pax DECIMAL(15,2),
    price_7_pax DECIMAL(15,2),
    price_8_pax DECIMAL(15,2),
    price_9_pax DECIMAL(15,2),
    price_10_pax DECIMAL(15,2),
    price_11_pax DECIMAL(15,2),
    price_12_pax DECIMAL(15,2),
    price_13_pax DECIMAL(15,2),
    price_14_pax DECIMAL(15,2),
    price_15_pax DECIMAL(15,2),
    price_16_pax DECIMAL(15,2),
    
    -- Bulk Pricing
    bulk_discount_threshold INTEGER,
    bulk_discount_percentage DECIMAL(5,2),
    bulk_discount_amount DECIMAL(15,2),
    
    -- Time-based Modifiers
    seasonal_multiplier DECIMAL(5,2) DEFAULT 1.0,
    weekend_multiplier DECIMAL(5,2) DEFAULT 1.0,
    holiday_multiplier DECIMAL(5,2) DEFAULT 1.0,
    peak_hour_multiplier DECIMAL(5,2) DEFAULT 1.0,
    
    -- Currency and Validity
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    effective_date DATE NOT NULL DEFAULT CURRENT_DATE,
    end_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Pricing Rules
    allows_discounts BOOLEAN DEFAULT TRUE,
    markup_percentage DECIMAL(5,2) DEFAULT 0,
    commission_percentage DECIMAL(5,2) DEFAULT 0,
    
    -- Metadata
    pricing_model VARCHAR(20) NOT NULL DEFAULT 'FIXED'
        CHECK (pricing_model IN ('FIXED', 'DYNAMIC', 'TIERED', 'NEGOTIABLE')),
    tax_inclusive BOOLEAN DEFAULT FALSE,
    requires_quote BOOLEAN DEFAULT FALSE,
    notes TEXT,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 1,
    
    -- Constraints
    CHECK (effective_date <= COALESCE(end_date, effective_date + INTERVAL '100 years')),
    CHECK (bulk_discount_percentage IS NULL OR (bulk_discount_percentage >= 0 AND bulk_discount_percentage <= 100))
);

-- =================================================================
-- Pricing Rules Engine
-- =================================================================
CREATE TABLE pricing_rules (
    id BIGSERIAL PRIMARY KEY,
    
    -- Rule Definition
    rule_name VARCHAR(100) NOT NULL,
    description TEXT,
    rule_code VARCHAR(50) UNIQUE,
    
    -- Rule Type and Action
    rule_type VARCHAR(20) NOT NULL 
        CHECK (rule_type IN ('DISCOUNT', 'SURCHARGE', 'SEASONAL', 'EARLY_BIRD', 'LAST_MINUTE', 'GROUP', 'LOYALTY', 'PROMOTIONAL')),
    action_type VARCHAR(20) NOT NULL 
        CHECK (action_type IN ('PERCENTAGE', 'FIXED_AMOUNT', 'MULTIPLIER', 'REPLACE_PRICE')),
    
    -- Rule Value
    rule_value DECIMAL(15,4) NOT NULL,
    maximum_discount DECIMAL(15,2),
    minimum_charge DECIMAL(15,2),
    
    -- Applicability
    applies_to VARCHAR(20) NOT NULL DEFAULT 'ALL'
        CHECK (applies_to IN ('ALL', 'STAFF', 'VEHICLE', 'PRODUCT', 'SERVICE')),
    category_filter VARCHAR(100), -- JSON array of category IDs
    product_filter VARCHAR(500), -- JSON array of product IDs
    
    -- Validity Period
    effective_date DATE NOT NULL DEFAULT CURRENT_DATE,
    expiry_date DATE,
    valid_days_of_week VARCHAR(20) DEFAULT '1,2,3,4,5,6,7', -- 1=Monday, 7=Sunday
    valid_time_start TIME,
    valid_time_end TIME,
    
    -- Priority and Status
    priority INTEGER NOT NULL DEFAULT 1,
    is_combinable BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    auto_apply BOOLEAN DEFAULT FALSE,
    
    -- Usage Limits
    max_uses_total INTEGER,
    max_uses_per_customer INTEGER,
    current_uses INTEGER DEFAULT 0,
    
    -- Customer Filters
    customer_type VARCHAR(20),
    minimum_order_value DECIMAL(15,2),
    loyalty_tier VARCHAR(20),
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    -- Constraints
    CHECK (effective_date <= COALESCE(expiry_date, effective_date + INTERVAL '100 years')),
    CHECK (rule_value > 0),
    CHECK (priority >= 1 AND priority <= 100)
);

-- =================================================================
-- Pricing Rule Conditions
-- =================================================================
CREATE TABLE pricing_rule_conditions (
    id BIGSERIAL PRIMARY KEY,
    
    -- Rule Reference
    pricing_rule_id BIGINT NOT NULL REFERENCES pricing_rules(id) ON DELETE CASCADE,
    
    -- Condition Definition
    condition_type VARCHAR(20) NOT NULL 
        CHECK (condition_type IN ('DATE_RANGE', 'TIME_RANGE', 'QUANTITY', 'AMOUNT', 'CUSTOMER_TYPE', 'PRODUCT_TYPE', 'LOCATION', 'DURATION')),
    condition_field VARCHAR(50) NOT NULL,
    condition_operator VARCHAR(10) NOT NULL 
        CHECK (condition_operator IN ('=', '!=', '>', '>=', '<', '<=', 'IN', 'NOT_IN', 'BETWEEN', 'LIKE')),
    condition_value VARCHAR(500) NOT NULL,
    
    -- Logical Operators
    logical_operator VARCHAR(3) DEFAULT 'AND'
        CHECK (logical_operator IN ('AND', 'OR')),
    condition_group INTEGER DEFAULT 1,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

-- =================================================================
-- Price Quotes
-- =================================================================
CREATE TABLE price_quotes (
    id BIGSERIAL PRIMARY KEY,
    
    -- Quote Identification
    quote_number VARCHAR(50) UNIQUE NOT NULL,
    quote_reference VARCHAR(100),
    
    -- Quote Details
    quote_date DATE NOT NULL DEFAULT CURRENT_DATE,
    valid_until DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'SENT', 'ACCEPTED', 'REJECTED', 'EXPIRED', 'CONVERTED')),
    
    -- Customer Information
    customer_id BIGINT,
    customer_name VARCHAR(200),
    customer_email VARCHAR(255),
    customer_phone VARCHAR(50),
    
    -- Pricing Summary
    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    
    -- Quote Metadata
    quote_type VARCHAR(20) DEFAULT 'STANDARD'
        CHECK (quote_type IN ('STANDARD', 'CUSTOM', 'PACKAGE', 'BULK')),
    payment_terms VARCHAR(100),
    special_conditions TEXT,
    internal_notes TEXT,
    
    -- Conversion Tracking
    converted_at TIMESTAMP,
    booking_reference VARCHAR(100),
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 1
);

-- =================================================================
-- Price Quote Items
-- =================================================================
CREATE TABLE price_quote_items (
    id BIGSERIAL PRIMARY KEY,
    
    -- Quote Reference
    quote_id BIGINT NOT NULL REFERENCES price_quotes(id) ON DELETE CASCADE,
    
    -- Item Details
    item_type VARCHAR(20) NOT NULL 
        CHECK (item_type IN ('STAFF', 'VEHICLE', 'PRODUCT', 'SERVICE', 'CUSTOM')),
    item_id BIGINT, -- Reference to staff/vehicle/product
    item_name VARCHAR(200) NOT NULL,
    item_description TEXT,
    
    -- Quantity and Pricing
    quantity DECIMAL(10,2) NOT NULL DEFAULT 1 CHECK (quantity > 0),
    unit_price DECIMAL(15,2) NOT NULL CHECK (unit_price >= 0),
    line_total DECIMAL(15,2) NOT NULL CHECK (line_total >= 0),
    
    -- Time-based Details
    duration_hours DECIMAL(10,2),
    service_date DATE,
    start_time TIME,
    end_time TIME,
    
    -- Additional Details
    participants INTEGER,
    distance_km DECIMAL(10,2),
    special_requirements TEXT,
    
    -- Pricing Rules Applied
    applied_rules VARCHAR(500), -- JSON array of rule IDs
    discount_amount DECIMAL(15,2) DEFAULT 0,
    discount_reason VARCHAR(200),
    
    -- Line Item Metadata
    is_optional BOOLEAN DEFAULT FALSE,
    display_order INTEGER DEFAULT 1,
    tax_rate DECIMAL(5,2) DEFAULT 0,
    tax_amount DECIMAL(15,2) DEFAULT 0,
    
    -- Audit Fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

-- =================================================================
-- Performance Indexes
-- =================================================================

-- Currency Rates Indexes
CREATE INDEX idx_currency_rates_from_to ON currency_rates(from_currency, to_currency);
CREATE INDEX idx_currency_rates_date ON currency_rates(rate_date DESC);
CREATE INDEX idx_currency_rates_active ON currency_rates(is_active) WHERE is_active = TRUE;

-- Pricing Categories Indexes
CREATE INDEX idx_pricing_categories_type ON pricing_categories(category_type);
CREATE INDEX idx_pricing_categories_active ON pricing_categories(active) WHERE active = TRUE;

-- Staff Pricing Indexes
CREATE INDEX idx_staff_pricing_staff ON staff_pricing(staff_id) WHERE staff_id IS NOT NULL;
CREATE INDEX idx_staff_pricing_role ON staff_pricing(staff_role);
CREATE INDEX idx_staff_pricing_dates ON staff_pricing(effective_date, end_date);
CREATE INDEX idx_staff_pricing_active ON staff_pricing(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_staff_pricing_currency ON staff_pricing(currency_code);

-- Vehicle Pricing Indexes
CREATE INDEX idx_vehicle_pricing_vehicle ON vehicle_pricing(vehicle_id) WHERE vehicle_id IS NOT NULL;
CREATE INDEX idx_vehicle_pricing_type ON vehicle_pricing(vehicle_type);
CREATE INDEX idx_vehicle_pricing_dates ON vehicle_pricing(effective_date, end_date);
CREATE INDEX idx_vehicle_pricing_active ON vehicle_pricing(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_vehicle_pricing_currency ON vehicle_pricing(currency_code);

-- Product Pricing Indexes
CREATE INDEX idx_product_pricing_product ON product_pricing(product_id);
CREATE INDEX idx_product_pricing_type ON product_pricing(product_type);
CREATE INDEX idx_product_pricing_dates ON product_pricing(effective_date, end_date);
CREATE INDEX idx_product_pricing_active ON product_pricing(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_product_pricing_currency ON product_pricing(currency_code);
CREATE INDEX idx_product_pricing_model ON product_pricing(pricing_model);

-- Pricing Rules Indexes
CREATE INDEX idx_pricing_rules_type ON pricing_rules(rule_type);
CREATE INDEX idx_pricing_rules_active ON pricing_rules(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_pricing_rules_dates ON pricing_rules(effective_date, expiry_date);
CREATE INDEX idx_pricing_rules_priority ON pricing_rules(priority);
CREATE INDEX idx_pricing_rules_applies_to ON pricing_rules(applies_to);

-- Quote Indexes
CREATE INDEX idx_price_quotes_number ON price_quotes(quote_number);
CREATE INDEX idx_price_quotes_customer ON price_quotes(customer_id) WHERE customer_id IS NOT NULL;
CREATE INDEX idx_price_quotes_status ON price_quotes(status);
CREATE INDEX idx_price_quotes_date ON price_quotes(quote_date);
CREATE INDEX idx_price_quotes_valid_until ON price_quotes(valid_until);

-- Quote Items Indexes
CREATE INDEX idx_quote_items_quote ON price_quote_items(quote_id);
CREATE INDEX idx_quote_items_type_id ON price_quote_items(item_type, item_id);
CREATE INDEX idx_quote_items_date ON price_quote_items(service_date);

-- =================================================================
-- Functions and Triggers
-- =================================================================

-- Function to update the updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Function to update version number
CREATE OR REPLACE FUNCTION increment_version()
RETURNS TRIGGER AS $$
BEGIN
    NEW.version = OLD.version + 1;
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers for automatic timestamp updates
CREATE TRIGGER update_currency_rates_updated_at 
    BEFORE UPDATE ON currency_rates 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_pricing_categories_updated_at 
    BEFORE UPDATE ON pricing_categories 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_staff_pricing_updated_at 
    BEFORE UPDATE ON staff_pricing 
    FOR EACH ROW EXECUTE FUNCTION increment_version();

CREATE TRIGGER update_vehicle_pricing_updated_at 
    BEFORE UPDATE ON vehicle_pricing 
    FOR EACH ROW EXECUTE FUNCTION increment_version();

CREATE TRIGGER update_product_pricing_updated_at 
    BEFORE UPDATE ON product_pricing 
    FOR EACH ROW EXECUTE FUNCTION increment_version();

CREATE TRIGGER update_pricing_rules_updated_at 
    BEFORE UPDATE ON pricing_rules 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_price_quotes_updated_at 
    BEFORE UPDATE ON price_quotes 
    FOR EACH ROW EXECUTE FUNCTION increment_version();

CREATE TRIGGER update_quote_items_updated_at 
    BEFORE UPDATE ON price_quote_items 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Function to calculate quote totals
CREATE OR REPLACE FUNCTION calculate_quote_totals()
RETURNS TRIGGER AS $$
BEGIN
    -- Recalculate quote totals when quote items change
    UPDATE price_quotes SET
        subtotal = (
            SELECT COALESCE(SUM(line_total), 0)
            FROM price_quote_items 
            WHERE quote_id = COALESCE(NEW.quote_id, OLD.quote_id)
        ),
        discount_amount = (
            SELECT COALESCE(SUM(discount_amount), 0)
            FROM price_quote_items 
            WHERE quote_id = COALESCE(NEW.quote_id, OLD.quote_id)
        ),
        tax_amount = (
            SELECT COALESCE(SUM(tax_amount), 0)
            FROM price_quote_items 
            WHERE quote_id = COALESCE(NEW.quote_id, OLD.quote_id)
        )
    WHERE id = COALESCE(NEW.quote_id, OLD.quote_id);
    
    -- Update total amount
    UPDATE price_quotes SET
        total_amount = subtotal - discount_amount + tax_amount
    WHERE id = COALESCE(NEW.quote_id, OLD.quote_id);
    
    RETURN COALESCE(NEW, OLD);
END;
$$ language 'plpgsql';

-- Trigger for quote total calculation
CREATE TRIGGER calculate_quote_totals_trigger
    AFTER INSERT OR UPDATE OR DELETE ON price_quote_items
    FOR EACH ROW EXECUTE FUNCTION calculate_quote_totals();

-- =================================================================
-- Views for Common Queries
-- =================================================================

-- Active Pricing View
CREATE VIEW active_pricing_view AS
SELECT 
    'STAFF' as pricing_type,
    sp.id,
    sp.staff_id as item_id,
    sp.staff_role as item_name,
    sp.hourly_rate as base_rate,
    sp.currency_code,
    sp.effective_date,
    sp.end_date,
    pc.category_name
FROM staff_pricing sp
LEFT JOIN pricing_categories pc ON sp.category_id = pc.id
WHERE sp.is_active = TRUE 
  AND sp.effective_date <= CURRENT_DATE 
  AND (sp.end_date IS NULL OR sp.end_date >= CURRENT_DATE)

UNION ALL

SELECT 
    'VEHICLE' as pricing_type,
    vp.id,
    vp.vehicle_id as item_id,
    vp.vehicle_type as item_name,
    vp.daily_rate as base_rate,
    vp.currency_code,
    vp.effective_date,
    vp.end_date,
    pc.category_name
FROM vehicle_pricing vp
LEFT JOIN pricing_categories pc ON vp.category_id = pc.id
WHERE vp.is_active = TRUE 
  AND vp.effective_date <= CURRENT_DATE 
  AND (vp.end_date IS NULL OR vp.end_date >= CURRENT_DATE)

UNION ALL

SELECT 
    'PRODUCT' as pricing_type,
    pp.id,
    pp.product_id as item_id,
    pp.product_type as item_name,
    pp.base_price as base_rate,
    pp.currency_code,
    pp.effective_date,
    pp.end_date,
    pc.category_name
FROM product_pricing pp
LEFT JOIN pricing_categories pc ON pp.category_id = pc.id
WHERE pp.is_active = TRUE 
  AND pp.effective_date <= CURRENT_DATE 
  AND (pp.end_date IS NULL OR pp.end_date >= CURRENT_DATE);

-- Current Exchange Rates View
CREATE VIEW current_exchange_rates AS
SELECT DISTINCT ON (from_currency, to_currency)
    from_currency,
    to_currency,
    exchange_rate,
    rate_date
FROM currency_rates
WHERE is_active = TRUE
ORDER BY from_currency, to_currency, rate_date DESC;

-- =================================================================
-- Sample Data for Development
-- =================================================================

-- Insert default pricing categories
INSERT INTO pricing_categories (category_name, description, category_type, default_currency) VALUES
('Staff Labor', 'Human resource pricing for various roles', 'STAFF', 'USD'),
('Vehicle Fleet', 'Vehicle rental and transportation pricing', 'VEHICLE', 'USD'),
('Tourism Products', 'Tours and activity pricing', 'PRODUCT', 'USD'),
('Professional Services', 'Consulting and professional service rates', 'SERVICE', 'USD'),
('Equipment Rental', 'Equipment and tool rental pricing', 'EQUIPMENT', 'USD');

-- Insert sample currency rates
INSERT INTO currency_rates (from_currency, to_currency, exchange_rate, source) VALUES
('USD', 'EUR', 0.85, 'ECB'),
('USD', 'GBP', 0.73, 'BOE'),
('USD', 'ZAR', 18.50, 'SARB'),
('EUR', 'USD', 1.18, 'ECB'),
('GBP', 'USD', 1.37, 'BOE'),
('ZAR', 'USD', 0.054, 'SARB');

-- Insert sample pricing rules
INSERT INTO pricing_rules (rule_name, description, rule_type, action_type, rule_value, effective_date, expiry_date) VALUES
('Early Bird Discount', '10% discount for bookings made 30 days in advance', 'EARLY_BIRD', 'PERCENTAGE', 10.0, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year'),
('Weekend Surcharge', '20% surcharge for weekend bookings', 'SURCHARGE', 'PERCENTAGE', 20.0, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year'),
('Group Discount', '15% discount for groups of 10 or more', 'GROUP', 'PERCENTAGE', 15.0, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year'),
('Last Minute Premium', '25% surcharge for bookings within 24 hours', 'LAST_MINUTE', 'PERCENTAGE', 25.0, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year');

-- =================================================================
-- Comments for Documentation
-- =================================================================

COMMENT ON TABLE currency_rates IS 'Exchange rates for multi-currency pricing support';
COMMENT ON TABLE pricing_categories IS 'Categories for organizing different types of pricing items';
COMMENT ON TABLE staff_pricing IS 'Labor rates for staff and human resources';
COMMENT ON TABLE vehicle_pricing IS 'Pricing for vehicles, equipment, and transportation';
COMMENT ON TABLE product_pricing IS 'Product and service pricing with tiered structures';
COMMENT ON TABLE pricing_rules IS 'Business rules for dynamic pricing calculations';
COMMENT ON TABLE price_quotes IS 'Generated price quotes for customers';
COMMENT ON TABLE price_quote_items IS 'Individual line items within price quotes';

COMMENT ON COLUMN staff_pricing.overtime_multiplier IS 'Multiplier for overtime rates (e.g., 1.5 = 150%)';
COMMENT ON COLUMN vehicle_pricing.free_km_allowance IS 'Free kilometers included in base price';
COMMENT ON COLUMN product_pricing.pricing_model IS 'Type of pricing model: FIXED, DYNAMIC, TIERED, or NEGOTIABLE';
COMMENT ON COLUMN pricing_rules.priority IS 'Rule priority (1=highest, 100=lowest)';

-- =================================================================
-- Migration Complete
-- =================================================================

-- Insert migration metadata
DO $$
DECLARE
    pricing_count INTEGER;
    rule_count INTEGER;
    category_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO pricing_count FROM 
        (SELECT id FROM staff_pricing UNION ALL 
         SELECT id FROM vehicle_pricing UNION ALL 
         SELECT id FROM product_pricing) as all_pricing;
    
    SELECT COUNT(*) INTO rule_count FROM pricing_rules;
    SELECT COUNT(*) INTO category_count FROM pricing_categories;
    
    RAISE NOTICE 'Pricing & Rate Management Database Initialization Complete:';
    RAISE NOTICE 'Categories: %', category_count;
    RAISE NOTICE 'Pricing Rules: %', rule_count;
    RAISE NOTICE 'Sample Data Ready: Currency rates, categories, and rules loaded';
    RAISE NOTICE 'Tables Created: 9 core tables with full audit trails';
    RAISE NOTICE 'Performance: 25+ indexes for optimized queries';
    RAISE NOTICE 'Features: Multi-currency, tiered pricing, business rules engine';
    
    RAISE NOTICE 'Schema ready for deployment across industries!';
END $$;