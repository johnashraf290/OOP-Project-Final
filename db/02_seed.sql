USE Semiramis1;
GO
/* IDs rely on IDENTITY starting at 1 on a freshly created schema (run 01_schema.sql first). */
INSERT INTO CURRENCIES VALUES ('EGP',N'Egyptian Pound'),('USD',N'US Dollar'),('EUR',N'Euro'),('GBP',N'British Pound Sterling');

INSERT INTO EXCHANGE_RATES (fx_rate_to_egp, fx_effective_date, cu_code) VALUES
 (1.000000,'2026-12-01','EGP'),(48.500000,'2026-12-01','USD'),(52.300000,'2026-12-01','EUR'),(61.200000,'2026-12-01','GBP');

INSERT INTO TRAVEL_AGENCIES (ta_name, ta_contact_person, ta_commission_rate) VALUES
 (N'Nile Dreams Tours',N'Hany Fawzy',8.00),(N'Pharaoh Travel',N'Mona Adel',10.00),(N'Luxor Sun Holidays',N'Karim Saad',7.50);
INSERT INTO AGENCY_PHONES VALUES (1,'+20952370001'),(1,'+201001110001'),(2,'+20952370002'),(3,'+20952370003');

INSERT INTO VISITS (v_date, v_arrival_time, v_nationality, v_party_size, ta_id) VALUES
 ('2026-12-01','10:30',N'German',24,1),('2026-12-01','14:00',N'Italian',18,2),('2026-12-02','09:15',N'American',30,3),('2026-12-02','16:45',N'British',12,NULL);

INSERT INTO EMPLOYEES (e_first_name, e_second_name, e_ssn, e_role, e_salary, supervisor_id) VALUES
 (N'Ashraf',N'Louis','29001011201111','Manager',25000,NULL),
 (N'Mahmoud',N'Hassan','29505051201112','Sales Consultant',9000,1),
 (N'Sara',N'Ibrahim','29908081201113','Cashier',7000,1),
 (N'Mina',N'Girgis','29203031201114','Goldsmith',12000,1),
 (N'Omar',N'Said','29707071201115','Goldsmith',11000,4);
INSERT INTO EMPLOYEE_PHONES VALUES (1,'+201000000001'),(2,'+201000000002'),(3,'+201000000003'),(4,'+201000000004'),(5,'+201000000005');

INSERT INTO CASH_DRAWER_SESSIONS (ds_opened_at, ds_closed_at, ds_opening_float, e_id) VALUES
 ('2026-12-01 09:00','2026-12-01 21:00',5000,3),('2026-12-02 09:00',NULL,5000,3);
INSERT INTO CASH_DRAWER_COUNTS (dc_counted_amount, dc_expected_amount, ds_id, cu_code) VALUES
 (48250.00,48300.00,1,'EGP'),(1200.00,1200.00,1,'USD'),(300.00,310.00,1,'EUR');

INSERT INTO CUSTOMERS (c_first_name,c_last_name,c_type,c_passport_no,c_national_id,c_nationality) VALUES
 (N'Hans',N'Becker','International Tourist','C01X00T47',NULL,N'German'),
 (N'Laura',N'Rossi','International Tourist','YA1234567',NULL,N'Italian'),
 (N'Khaled',N'Nabil','Local',NULL,'28801011201234',N'Egyptian'),
 (N'Dina',N'Farouk','VIP',NULL,'29005051201235',N'Egyptian');
INSERT INTO CUSTOMER_PHONES VALUES (1,'+4915112345678'),(2,'+393331234567'),(3,'+201112223334'),(4,'+201223334445'),(4,'+20952380000');

INSERT INTO SUPPLIERS (s_name,s_type,s_tax_no) VALUES
 (N'Cairo Bullion House','Raw Bullion','TX-100-201'),(N'Sinai Stones Co.','Precious Stones','TX-100-202'),(N'Karnak Papyrus Studio','Papyrus','TX-100-203');
INSERT INTO SUPPLIER_PHONES VALUES (1,'+20225790001'),(2,'+20692350002'),(3,'+20952340003'),(3,'+201000300003');

INSERT INTO METALS (m_name,m_purity_grade,m_fineness,m_sell_per_g,m_buy_per_g,m_effective_date) VALUES
 ('Yellow Gold','18K',750,3900,3700,'2026-12-01'),
 ('Yellow Gold','21K',875,4550,4350,'2026-12-01'),
 ('Silver','925 Sterling',925,60,50,'2026-12-01'),
 ('Platinum','950',950,3300,3100,'2026-12-01');

INSERT INTO PRODUCTS (p_sku,p_name,p_category,p_base_price,p_size,p_color,p_price_adj) VALUES
 ('GJ-RING-001',N'Cartouche Gold Ring','Gold Jewelry',0,'7','Yellow',0),
 ('GJ-CHAIN-002',N'Ankh Pendant Chain','Gold Jewelry',0,'45cm','Yellow',0),
 ('GJ-EAR-003',N'Turquoise Drop Earrings','Gold Jewelry',0,NULL,'Yellow',0),
 ('SV-BRAC-004',N'Silver Scarab Bracelet','Silver',900,'18cm','Silver',0),
 ('AL-STAT-005',N'Alabaster Isis Statuette','Alabaster',1200,'20cm','White',0),
 ('PP-SCRL-006',N'Hand-painted Papyrus Scroll','Papyrus',350,'40x60','Natural',50);
INSERT INTO SUPPLIES VALUES (1,1),(1,2),(1,3),(2,3),(3,6),(1,4);

INSERT INTO JEWELRY_ITEMS (j_tag_no,j_hallmark_no,j_gross_weight,j_status,p_id,m_id) VALUES
 ('TAG-0001','EAA-18-1001',6.250,'In Showcase',1,1),
 ('TAG-0002','EAA-21-1002',12.400,'In Showcase',2,2),
 ('TAG-0003','EAA-18-1003',8.100,'In Showcase',3,1),
 ('TAG-0004','EAA-925-1004',22.000,'Sold',4,3);
INSERT INTO ITEM_STONES (st_name,st_carat_weight,st_clarity,st_color,j_id) VALUES
 ('Turquoise',2.500,NULL,'Vivid Blue',3),('Diamond',0.300,'VS2','D-F Colorless',1),('Diamond',0.150,'VVS1','D-F Colorless',1);

INSERT INTO CUSTOMIZED_ORDERS (co_engraved_text,co_order_date,co_due_date,co_status,c_id) VALUES
 (N'Khaled & Dina','2026-11-28','2026-12-10','Goldsmithing',3),
 (N'LAURA','2026-11-30','2026-12-07','Ingot Casting',2);
INSERT INTO INVOLVES VALUES (1,1),(2,2);
INSERT INTO CRAFTS VALUES (4,1),(5,1),(4,2);

INSERT INTO SALES (sl_invoice_no,sl_date,sl_discount,c_id,e_id,v_id) VALUES
 ('INV-2026-0001','2026-12-01 11:10',200,1,2,1),
 ('INV-2026-0002','2026-12-01 15:20',0,2,2,2),
 ('INV-2026-0003','2026-12-02 10:05',0,NULL,3,NULL);
INSERT INTO SALE_LINES (sll_date,sll_tag_no,sll_qty,sll_weight_g,sll_applied_rate,sll_making_charge,sl_id,p_id) VALUES
 ('2026-12-01','TAG-0001',1,6.250,3900,600,1,1),
 ('2026-12-01','TAG-0004',1,22.000,60,300,1,4),
 ('2026-12-01',NULL,1,0,0,1550,2,5),
 ('2026-12-02',NULL,2,0,0,400,3,6);
INSERT INTO PAYMENTS (py_date,py_method,py_amount,py_exchange_rate,sl_id,cu_code) VALUES
 ('2026-12-01 11:15','Visa',500.00,48.5,1,'USD'),
 ('2026-12-01 15:25','Cash',30.00,52.3,2,'EUR'),
 ('2026-12-02 10:07','Cash',800.00,1,3,'EGP');
GO
