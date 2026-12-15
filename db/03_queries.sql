USE Semiramis1;
GO
-- Q1: invoice totals (derived sl_grand_total)
SELECT * FROM vw_SaleTotals ORDER BY sl_id;

-- Q2: revenue per travel agency and commission owed
SELECT ta.ta_name, SUM(t.sl_grand_total) AS revenue,
       SUM(t.sl_grand_total) * ta.ta_commission_rate / 100 AS commission_egp
FROM TRAVEL_AGENCIES ta
JOIN VISITS v ON v.ta_id = ta.ta_id
JOIN SALES s ON s.v_id = v.v_id
JOIN vw_SaleTotals t ON t.sl_id = s.sl_id
GROUP BY ta.ta_name, ta.ta_commission_rate;

-- Q3: paid (converted to EGP) vs due, per invoice
SELECT t.sl_invoice_no, t.sl_grand_total AS due_egp,
       ISNULL(SUM(p.py_amount * p.py_exchange_rate),0) AS paid_egp
FROM vw_SaleTotals t LEFT JOIN PAYMENTS p ON p.sl_id = t.sl_id
GROUP BY t.sl_invoice_no, t.sl_grand_total;

-- Q4: drawers with a shortage/overage
SELECT * FROM vw_DrawerVariance WHERE dc_variance <> 0;

-- Q5: open custom orders with their craftsmen
SELECT co.co_id, co.co_engraved_text, co.co_status, co.co_due_date,
       STRING_AGG(e.e_first_name, ', ') AS craftsmen
FROM CUSTOMIZED_ORDERS co
JOIN CRAFTS cr ON cr.co_id = co.co_id
JOIN EMPLOYEES e ON e.e_id = cr.e_id
WHERE co.co_status <> 'Ready'
GROUP BY co.co_id, co.co_engraved_text, co.co_status, co.co_due_date;

-- Q6: jewelry stock value at current sell rate (net metal weight x gram rate)
SELECT j.j_tag_no, m.m_purity_grade, n.j_net_metal_weight,
       n.j_net_metal_weight * m.m_sell_per_g AS metal_value_egp
FROM JEWELRY_ITEMS j
JOIN METALS m ON m.m_id = j.m_id
JOIN vw_JewelryNetWeight n ON n.j_id = j.j_id
WHERE j.j_status = 'In Showcase';

-- Q7: employee hierarchy
SELECT e.e_first_name AS employee, s.e_first_name AS supervisor
FROM EMPLOYEES e LEFT JOIN EMPLOYEES s ON s.e_id = e.supervisor_id;
GO
