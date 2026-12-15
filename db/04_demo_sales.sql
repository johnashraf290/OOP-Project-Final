/* =====================================================================
   OPTIONAL - demo data so the Dashboard looks alive.
   Run AFTER 01_schema.sql and 02_seed.sql. Safe to run again: it first
   removes the rows it created earlier (invoice numbers 'DEMO-%').
   Creates 90 invoices spread over the last 30 days, with lines and one
   payment each. Prices are plausible, not real shop data.
   ===================================================================== */
USE Semiramis1;
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRAN;

/* 1. remove an earlier demo run (PAYMENTS has no cascade, SALE_LINES does) */
DELETE FROM PAYMENTS WHERE sl_id IN (SELECT sl_id FROM SALES WHERE sl_invoice_no LIKE 'DEMO-%');
DELETE FROM SALES WHERE sl_invoice_no LIKE 'DEMO-%';

/* 2. invoices: customers 1-4 (every 5th is a walk-in), employees 2 or 3, visits 1-4 on every 3rd invoice */
;WITH n AS (
    SELECT TOP (90) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS i
    FROM sys.all_objects a CROSS JOIN sys.all_objects b
)
INSERT INTO SALES (sl_invoice_no, sl_date, sl_discount, c_id, e_id, v_id)
SELECT 'DEMO-' + RIGHT('0000' + CAST(i AS VARCHAR(4)), 4),
       DATEADD(MINUTE, 600 + (i * 37) % 480,
               CAST(DATEADD(DAY, -((i * 7) % 30), CAST(SYSDATETIME() AS DATE)) AS DATETIME2(0))),
       0,
       CASE WHEN i % 5 = 0 THEN NULL ELSE 1 + (i % 4) END,
       CASE WHEN i % 2 = 0 THEN 2 ELSE 3 END,
       CASE WHEN i % 3 = 0 THEN 1 + (i % 4) ELSE NULL END
FROM n;

/* 3. lines: one for every invoice, a second one unless the invoice number is a multiple of 3 */
INSERT INTO SALE_LINES (sll_date, sll_tag_no, sll_qty, sll_weight_g, sll_applied_rate, sll_making_charge, sl_id, p_id)
SELECT CAST(s.sl_date AS DATE),
       NULL,
       CASE WHEN q.p = 6 THEN 1 + (a.i % 3) ELSE 1 END,
       m.w,
       m.r,
       CASE WHEN q.p IN (1, 2, 3) THEN CAST(m.w * m.r * 0.12 AS DECIMAL(12, 2))
            WHEN q.p = 4 THEN CAST(900 + m.w * m.r * 0.25 AS DECIMAL(12, 2))
            WHEN q.p = 5 THEN CAST(1200 AS DECIMAL(12, 2))
            ELSE CAST(400 AS DECIMAL(12, 2)) END,
       s.sl_id,
       q.p
FROM SALES s
CROSS APPLY (SELECT CAST(RIGHT(s.sl_invoice_no, 4) AS INT) AS i) AS a
CROSS APPLY (VALUES (0), (1)) AS k(j)
CROSS APPLY (SELECT ((a.i + k.j * 2) % 6) + 1 AS p) AS q
CROSS APPLY (SELECT
        CASE WHEN q.p IN (1, 2, 3) THEN CAST(3.5 + (a.i % 15) AS DECIMAL(10, 3))
             WHEN q.p = 4 THEN CAST(18 + (a.i % 10) AS DECIMAL(10, 3))
             ELSE CAST(0 AS DECIMAL(10, 3)) END AS w,
        CASE WHEN q.p = 2 THEN CAST(4550 AS DECIMAL(12, 2))
             WHEN q.p IN (1, 3) THEN CAST(3900 AS DECIMAL(12, 2))
             WHEN q.p = 4 THEN CAST(60 AS DECIMAL(12, 2))
             ELSE CAST(0 AS DECIMAL(12, 2)) END AS r) AS m
WHERE s.sl_invoice_no LIKE 'DEMO-%'
  AND (k.j = 0 OR a.i % 3 <> 0);

/* 4. VIP customer (id 4) gets the 10% discount, like the application does */
UPDATE s
SET s.sl_discount = CAST(0.10 * t.lines_total AS DECIMAL(12, 2))
FROM SALES s
JOIN vw_SaleTotals t ON t.sl_id = s.sl_id
WHERE s.sl_invoice_no LIKE 'DEMO-%' AND s.c_id = 4;

/* 5. one payment settles each invoice, rotating currency and method */
INSERT INTO PAYMENTS (py_date, py_method, py_amount, py_exchange_rate, sl_id, cu_code)
SELECT s.sl_date,
       CASE a.i % 3 WHEN 0 THEN 'Cash' WHEN 1 THEN 'Visa' ELSE 'Mastercard' END,
       CAST(t.sl_grand_total / f.fx AS DECIMAL(14, 2)),
       f.fx,
       s.sl_id,
       f.cu
FROM SALES s
JOIN vw_SaleTotals t ON t.sl_id = s.sl_id
CROSS APPLY (SELECT CAST(RIGHT(s.sl_invoice_no, 4) AS INT) AS i) AS a
CROSS APPLY (SELECT CASE a.i % 3 WHEN 0 THEN 'EGP' WHEN 1 THEN 'USD' ELSE 'EUR' END AS cu,
                    CASE a.i % 3 WHEN 0 THEN CAST(1 AS DECIMAL(18, 6))
                                 WHEN 1 THEN CAST(48.5 AS DECIMAL(18, 6))
                                 ELSE CAST(52.3 AS DECIMAL(18, 6)) END AS fx) AS f
WHERE s.sl_invoice_no LIKE 'DEMO-%';

COMMIT TRAN;

/* quick check */
SELECT COUNT(*) AS demo_invoices, SUM(t.sl_grand_total) AS demo_revenue_egp
FROM vw_SaleTotals t WHERE t.sl_invoice_no LIKE 'DEMO-%';
GO
