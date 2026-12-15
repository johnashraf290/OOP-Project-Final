/* ============================================================
   Semiramis 1 - SQL Server implementation (from Phase 2 schema)
   17 entity tables + 4 multi-valued phone tables + 3 M:N tables
   Rule used for FKs: child participation TOTAL -> NOT NULL,
                      child participation PARTIAL -> NULL allowed.
   ============================================================ */
IF DB_ID(N'Semiramis1') IS NULL CREATE DATABASE Semiramis1;
GO
USE Semiramis1;
GO

/* ---------- Drop in dependency order (re-runnable) ---------- */
DROP VIEW  IF EXISTS vw_SaleTotals, vw_JewelryNetWeight, vw_DrawerVariance;
DROP TABLE IF EXISTS CRAFTS, INVOLVES, SUPPLIES,
    AGENCY_PHONES, CUSTOMER_PHONES, EMPLOYEE_PHONES, SUPPLIER_PHONES,
    ITEM_STONES, JEWELRY_ITEMS, CUSTOMIZED_ORDERS,
    PAYMENTS, SALE_LINES, SALES,
    CASH_DRAWER_COUNTS, CASH_DRAWER_SESSIONS,
    EXCHANGE_RATES, VISITS, TRAVEL_AGENCIES,
    PRODUCTS, SUPPLIERS, METALS, CUSTOMERS, EMPLOYEES, CURRENCIES;
GO

/* ---------- Sector 3 base ---------- */
CREATE TABLE CURRENCIES (
    cu_code  CHAR(3)       NOT NULL CONSTRAINT PK_CURRENCIES PRIMARY KEY,
    cu_name  NVARCHAR(50)  NOT NULL
);

CREATE TABLE EXCHANGE_RATES (
    fx_id             INT IDENTITY(1,1) CONSTRAINT PK_EXCHANGE_RATES PRIMARY KEY,
    fx_rate_to_egp    DECIMAL(18,6) NOT NULL CONSTRAINT CK_fx_rate CHECK (fx_rate_to_egp > 0),
    fx_effective_date DATE          NOT NULL,
    cu_code           CHAR(3)       NOT NULL   -- Set_Rate (Total)
        CONSTRAINT FK_fx_currency REFERENCES CURRENCIES(cu_code),
    CONSTRAINT UQ_fx_currency_date UNIQUE (cu_code, fx_effective_date)
);

/* ---------- Sector 1: tourism ---------- */
CREATE TABLE TRAVEL_AGENCIES (
    ta_id              INT IDENTITY(1,1) CONSTRAINT PK_TRAVEL_AGENCIES PRIMARY KEY,
    ta_name            NVARCHAR(120) NOT NULL,
    ta_contact_person  NVARCHAR(100) NULL,
    ta_commission_rate DECIMAL(5,2)  NOT NULL
        CONSTRAINT CK_ta_commission CHECK (ta_commission_rate BETWEEN 0 AND 100)
);
CREATE TABLE AGENCY_PHONES (
    ta_id        INT          NOT NULL CONSTRAINT FK_agph_agency REFERENCES TRAVEL_AGENCIES(ta_id) ON DELETE CASCADE,
    ta_phone_number VARCHAR(25) NOT NULL,
    CONSTRAINT PK_AGENCY_PHONES PRIMARY KEY (ta_id, ta_phone_number)
);

CREATE TABLE VISITS (
    v_id           INT IDENTITY(1,1) CONSTRAINT PK_VISITS PRIMARY KEY,
    v_date         DATE         NOT NULL,
    v_arrival_time TIME(0)      NULL,
    v_nationality  NVARCHAR(60) NULL,
    v_party_size   INT          NOT NULL CONSTRAINT CK_v_party CHECK (v_party_size > 0),
    ta_id          INT          NULL    -- Organizes (visit side Partial)
        CONSTRAINT FK_visit_agency REFERENCES TRAVEL_AGENCIES(ta_id)
);

/* ---------- Sector 2: customers & custom orders ---------- */
CREATE TABLE CUSTOMERS (
    c_id          INT IDENTITY(1,1) CONSTRAINT PK_CUSTOMERS PRIMARY KEY,
    c_first_name  NVARCHAR(60) NOT NULL,   -- component of composite c_name
    c_last_name   NVARCHAR(60) NOT NULL,
    c_type        VARCHAR(25)  NOT NULL
        CONSTRAINT CK_c_type CHECK (c_type IN ('International Tourist','Local','VIP')),
    c_passport_no VARCHAR(20)  NULL,
    c_national_id VARCHAR(20)  NULL,
    c_nationality NVARCHAR(60) NULL
);
CREATE TABLE CUSTOMER_PHONES (
    c_id           INT         NOT NULL CONSTRAINT FK_cph_customer REFERENCES CUSTOMERS(c_id) ON DELETE CASCADE,
    c_phone_number VARCHAR(25) NOT NULL,
    CONSTRAINT PK_CUSTOMER_PHONES PRIMARY KEY (c_id, c_phone_number)
);

CREATE TABLE CUSTOMIZED_ORDERS (
    co_id           INT IDENTITY(1,1) CONSTRAINT PK_CUSTOMIZED_ORDERS PRIMARY KEY,
    co_engraved_text NVARCHAR(200) NULL,
    co_order_date   DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    co_due_date     DATE         NOT NULL,
    co_status       VARCHAR(20)  NOT NULL DEFAULT 'Ingot Casting'
        CONSTRAINT CK_co_status CHECK (co_status IN ('Ingot Casting','Goldsmithing','Hallmarking','Ready')),
    c_id            INT          NOT NULL   -- Requests (order side Total)
        CONSTRAINT FK_co_customer REFERENCES CUSTOMERS(c_id),
    CONSTRAINT CK_co_dates CHECK (co_due_date >= CAST(co_order_date AS DATE))
);

/* ---------- Sector 4: staff & cash drawer ---------- */
CREATE TABLE EMPLOYEES (
    e_id          INT IDENTITY(1,1) CONSTRAINT PK_EMPLOYEES PRIMARY KEY,
    e_first_name  NVARCHAR(60) NOT NULL,
    e_second_name NVARCHAR(60) NOT NULL,
    e_ssn         VARCHAR(20)  NOT NULL CONSTRAINT UQ_e_ssn UNIQUE,
    e_role        VARCHAR(30)  NOT NULL
        CONSTRAINT CK_e_role CHECK (e_role IN ('Cashier','Goldsmith','Sales Consultant','Manager')),
    e_salary      DECIMAL(12,2) NOT NULL CONSTRAINT CK_e_salary CHECK (e_salary >= 0),
    supervisor_id INT NULL                 -- Supervises (recursive, Partial)
        CONSTRAINT FK_emp_supervisor REFERENCES EMPLOYEES(e_id)
);
CREATE TABLE EMPLOYEE_PHONES (
    e_id           INT         NOT NULL CONSTRAINT FK_eph_employee REFERENCES EMPLOYEES(e_id) ON DELETE CASCADE,
    e_phone_number VARCHAR(25) NOT NULL,
    CONSTRAINT PK_EMPLOYEE_PHONES PRIMARY KEY (e_id, e_phone_number)
);

CREATE TABLE CASH_DRAWER_SESSIONS (
    ds_id            INT IDENTITY(1,1) CONSTRAINT PK_CASH_DRAWER_SESSIONS PRIMARY KEY,
    ds_opened_at     DATETIME2(0) NOT NULL,
    ds_closed_at     DATETIME2(0) NULL,
    ds_opening_float DECIMAL(12,2) NOT NULL CONSTRAINT CK_ds_float CHECK (ds_opening_float >= 0),
    e_id             INT NULL              -- Operates (Partial both sides in Table 1.7)
        CONSTRAINT FK_ds_employee REFERENCES EMPLOYEES(e_id),
    CONSTRAINT CK_ds_times CHECK (ds_closed_at IS NULL OR ds_closed_at >= ds_opened_at)
);
CREATE TABLE CASH_DRAWER_COUNTS (
    dc_id              INT IDENTITY(1,1) CONSTRAINT PK_CASH_DRAWER_COUNTS PRIMARY KEY,
    dc_counted_amount  DECIMAL(14,2) NOT NULL,
    dc_expected_amount DECIMAL(14,2) NOT NULL,
    dc_variance AS (dc_counted_amount - dc_expected_amount),   -- derived, not stored
    ds_id   INT     NOT NULL CONSTRAINT FK_dc_session  REFERENCES CASH_DRAWER_SESSIONS(ds_id),  -- Counts (Total)
    cu_code CHAR(3) NOT NULL CONSTRAINT FK_dc_currency REFERENCES CURRENCIES(cu_code)           -- Denominated_by (Total)
);

/* ---------- Sector 5: suppliers, products, jewelry ---------- */
CREATE TABLE SUPPLIERS (
    s_id     INT IDENTITY(1,1) CONSTRAINT PK_SUPPLIERS PRIMARY KEY,
    s_name   NVARCHAR(120) NOT NULL,
    s_type   VARCHAR(20)   NOT NULL
        CONSTRAINT CK_s_type CHECK (s_type IN ('Raw Bullion','Precious Stones','Papyrus','Alabaster')),
    s_tax_no VARCHAR(30)   NULL CONSTRAINT UQ_s_tax UNIQUE
);
CREATE TABLE SUPPLIER_PHONES (
    s_id           INT         NOT NULL CONSTRAINT FK_sph_supplier REFERENCES SUPPLIERS(s_id) ON DELETE CASCADE,
    s_phone_number VARCHAR(25) NOT NULL,
    CONSTRAINT PK_SUPPLIER_PHONES PRIMARY KEY (s_id, s_phone_number)
);

CREATE TABLE PRODUCTS (
    p_id         INT IDENTITY(1,1) CONSTRAINT PK_PRODUCTS PRIMARY KEY,
    p_sku        VARCHAR(30)   NOT NULL CONSTRAINT UQ_p_sku UNIQUE,
    p_name       NVARCHAR(120) NOT NULL,
    p_category   VARCHAR(20)   NOT NULL
        CONSTRAINT CK_p_category CHECK (p_category IN ('Gold Jewelry','Silver','Alabaster','Papyrus')),
    p_base_price DECIMAL(12,2) NOT NULL CONSTRAINT CK_p_price CHECK (p_base_price >= 0),
    p_size       VARCHAR(30)   NULL,
    p_color      VARCHAR(30)   NULL,
    p_price_adj  DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE METALS (
    m_id             INT IDENTITY(1,1) CONSTRAINT PK_METALS PRIMARY KEY,
    m_name           VARCHAR(30)  NOT NULL
        CONSTRAINT CK_m_name CHECK (m_name IN ('Yellow Gold','White Gold','Silver','Platinum')),
    m_purity_grade   VARCHAR(15)  NOT NULL,
    m_fineness       INT          NOT NULL CONSTRAINT CK_m_fineness CHECK (m_fineness BETWEEN 1 AND 999),
    m_sell_per_g     DECIMAL(12,2) NOT NULL CONSTRAINT CK_m_sell CHECK (m_sell_per_g >= 0),
    m_buy_per_g      DECIMAL(12,2) NOT NULL CONSTRAINT CK_m_buy  CHECK (m_buy_per_g  >= 0),
    m_effective_date DATE         NOT NULL,
    CONSTRAINT CK_m_spread CHECK (m_buy_per_g <= m_sell_per_g)
);

CREATE TABLE JEWELRY_ITEMS (
    j_id           INT IDENTITY(1,1) CONSTRAINT PK_JEWELRY_ITEMS PRIMARY KEY,
    j_tag_no       VARCHAR(30)  NOT NULL CONSTRAINT UQ_j_tag UNIQUE,
    j_hallmark_no  VARCHAR(30)  NULL,
    j_gross_weight DECIMAL(10,3) NOT NULL CONSTRAINT CK_j_weight CHECK (j_gross_weight > 0),
    j_status       VARCHAR(15)  NOT NULL DEFAULT 'In Showcase'
        CONSTRAINT CK_j_status CHECK (j_status IN ('In Showcase','Workshop','Sold','Reserved')),
    p_id INT NOT NULL CONSTRAINT FK_j_product REFERENCES PRODUCTS(p_id),  -- Instantiates (Total)
    m_id INT NOT NULL CONSTRAINT FK_j_metal   REFERENCES METALS(m_id)     -- Grades (Total)
);
CREATE TABLE ITEM_STONES (
    st_id           INT IDENTITY(1,1) CONSTRAINT PK_ITEM_STONES PRIMARY KEY,
    st_name         VARCHAR(30)  NOT NULL,
    st_carat_weight DECIMAL(8,3) NOT NULL CONSTRAINT CK_st_carat CHECK (st_carat_weight > 0),
    st_clarity      VARCHAR(10)  NULL,
    st_color        VARCHAR(40)  NULL,
    j_id INT NOT NULL CONSTRAINT FK_st_jewelry REFERENCES JEWELRY_ITEMS(j_id) ON DELETE CASCADE -- Adorned (Total)
);

/* ---------- Sector 3: sales ---------- */
CREATE TABLE SALES (
    sl_id         INT IDENTITY(1,1) CONSTRAINT PK_SALES PRIMARY KEY,
    sl_invoice_no VARCHAR(30)   NOT NULL CONSTRAINT UQ_sl_invoice UNIQUE,
    sl_date       DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    sl_discount   DECIMAL(12,2) NOT NULL DEFAULT 0 CONSTRAINT CK_sl_discount CHECK (sl_discount >= 0),
    c_id INT NULL CONSTRAINT FK_sale_customer  REFERENCES CUSTOMERS(c_id),   -- Transacts (Partial: walk-ins)
    e_id INT NOT NULL CONSTRAINT FK_sale_employee REFERENCES EMPLOYEES(e_id),-- Processes (Total)
    v_id INT NULL CONSTRAINT FK_sale_visit     REFERENCES VISITS(v_id)       -- Generates (Partial)
);
CREATE TABLE SALE_LINES (
    sll_id            INT IDENTITY(1,1) CONSTRAINT PK_SALE_LINES PRIMARY KEY,
    sll_date          DATE          NOT NULL DEFAULT CAST(SYSDATETIME() AS DATE),
    sll_tag_no        VARCHAR(30)   NULL,
    sll_qty           INT           NOT NULL DEFAULT 1 CONSTRAINT CK_sll_qty CHECK (sll_qty > 0),
    sll_weight_g      DECIMAL(10,3) NOT NULL DEFAULT 0 CONSTRAINT CK_sll_w CHECK (sll_weight_g >= 0),
    sll_applied_rate  DECIMAL(12,2) NOT NULL DEFAULT 0 CONSTRAINT CK_sll_r CHECK (sll_applied_rate >= 0),
    sll_making_charge DECIMAL(12,2) NOT NULL DEFAULT 0 CONSTRAINT CK_sll_m CHECK (sll_making_charge >= 0),
    sll_line_total AS ((sll_weight_g * sll_applied_rate + sll_making_charge) * sll_qty),  -- derived
    sl_id INT NOT NULL CONSTRAINT FK_sll_sale    REFERENCES SALES(sl_id) ON DELETE CASCADE, -- Includes (Total)
    p_id  INT NULL     CONSTRAINT FK_sll_product REFERENCES PRODUCTS(p_id)                  -- Itemizes (Partial)
);
CREATE TABLE PAYMENTS (
    py_id            INT IDENTITY(1,1) CONSTRAINT PK_PAYMENTS PRIMARY KEY,
    py_date          DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    py_method        VARCHAR(20)   NOT NULL
        CONSTRAINT CK_py_method CHECK (py_method IN ('Cash','Visa','Mastercard','Wire Transfer')),
    py_amount        DECIMAL(14,2) NOT NULL CONSTRAINT CK_py_amount CHECK (py_amount > 0),
    py_exchange_rate DECIMAL(18,6) NOT NULL DEFAULT 1 CONSTRAINT CK_py_rate CHECK (py_exchange_rate > 0),
    sl_id   INT     NOT NULL CONSTRAINT FK_py_sale     REFERENCES SALES(sl_id),         -- Settles (Total)
    cu_code CHAR(3) NOT NULL CONSTRAINT FK_py_currency REFERENCES CURRENCIES(cu_code)   -- Denominates (Total)
);

/* ---------- M:N junction tables ---------- */
CREATE TABLE SUPPLIES (
    s_id INT NOT NULL CONSTRAINT FK_supplies_s REFERENCES SUPPLIERS(s_id),
    p_id INT NOT NULL CONSTRAINT FK_supplies_p REFERENCES PRODUCTS(p_id),
    CONSTRAINT PK_SUPPLIES PRIMARY KEY (s_id, p_id)
);
CREATE TABLE INVOLVES (
    co_id INT NOT NULL CONSTRAINT FK_involves_co REFERENCES CUSTOMIZED_ORDERS(co_id) ON DELETE CASCADE,
    p_id  INT NOT NULL CONSTRAINT FK_involves_p  REFERENCES PRODUCTS(p_id),
    CONSTRAINT PK_INVOLVES PRIMARY KEY (co_id, p_id)
);
CREATE TABLE CRAFTS (
    e_id  INT NOT NULL CONSTRAINT FK_crafts_e  REFERENCES EMPLOYEES(e_id),
    co_id INT NOT NULL CONSTRAINT FK_crafts_co REFERENCES CUSTOMIZED_ORDERS(co_id) ON DELETE CASCADE,
    CONSTRAINT PK_CRAFTS PRIMARY KEY (e_id, co_id)
);
GO

/* ---------- Derived attributes exposed as views ---------- */
CREATE VIEW vw_SaleTotals AS
SELECT s.sl_id, s.sl_invoice_no, s.sl_date, s.sl_discount,
       ISNULL(SUM(l.sll_line_total), 0)                    AS lines_total,
       ISNULL(SUM(l.sll_line_total), 0) - s.sl_discount    AS sl_grand_total   -- derived
FROM SALES s LEFT JOIN SALE_LINES l ON l.sl_id = s.sl_id
GROUP BY s.sl_id, s.sl_invoice_no, s.sl_date, s.sl_discount;
GO
CREATE VIEW vw_JewelryNetWeight AS
SELECT j.j_id, j.j_tag_no, j.j_gross_weight,
       j.j_gross_weight - ISNULL(SUM(st.st_carat_weight), 0) * 0.2 AS j_net_metal_weight  -- 1 ct = 0.2 g
FROM JEWELRY_ITEMS j LEFT JOIN ITEM_STONES st ON st.j_id = j.j_id
GROUP BY j.j_id, j.j_tag_no, j.j_gross_weight;
GO
CREATE VIEW vw_DrawerVariance AS
SELECT d.ds_id, d.ds_opened_at, c.cu_code, c.dc_counted_amount, c.dc_expected_amount, c.dc_variance
FROM CASH_DRAWER_SESSIONS d JOIN CASH_DRAWER_COUNTS c ON c.ds_id = d.ds_id;
GO
