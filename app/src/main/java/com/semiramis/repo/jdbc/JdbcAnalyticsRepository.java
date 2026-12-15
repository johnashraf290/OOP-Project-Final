package com.semiramis.repo.jdbc;

import com.semiramis.repo.AnalyticsRepository;
import com.semiramis.repo.LineFact;
import com.semiramis.repo.SaleFact;
import java.util.ArrayList;

/** Flat read-only facts for the dashboard. All grouping happens in Java (see SalesAnalytics). */
public class JdbcAnalyticsRepository implements AnalyticsRepository {

    @Override public ArrayList<SaleFact> sales() {
        String sql = "SELECT t.sl_invoice_no, CAST(t.sl_date AS DATE), ISNULL(c.c_type, 'Walk-in'), ta.ta_name, "
                + "       t.sl_grand_total, ISNULL(t.sl_grand_total * ta.ta_commission_rate / 100, 0) "
                + "FROM vw_SaleTotals t "
                + "JOIN SALES s ON s.sl_id = t.sl_id "
                + "LEFT JOIN CUSTOMERS c ON c.c_id = s.c_id "
                + "LEFT JOIN VISITS v ON v.v_id = s.v_id "
                + "LEFT JOIN TRAVEL_AGENCIES ta ON ta.ta_id = v.ta_id "
                + "ORDER BY t.sl_date, t.sl_invoice_no";
        ArrayList<SaleFact> out = new ArrayList<>();
        for (Object[] r : Jdbc.rows(sql)) {
            out.add(new SaleFact(Jdbc.text(r[0]), Jdbc.date(r[1]), Jdbc.text(r[2]), Jdbc.text(r[3]),
                    Jdbc.decimal(r[4]), Jdbc.decimal(r[5])));
        }
        return out;
    }

    @Override public ArrayList<LineFact> lines() {
        String sql = "SELECT s.sl_invoice_no, CAST(s.sl_date AS DATE), ISNULL(p.p_category, 'Other'), "
                + "       ISNULL(p.p_name, '-'), l.sll_weight_g, l.sll_line_total "
                + "FROM SALE_LINES l "
                + "JOIN SALES s ON s.sl_id = l.sl_id "
                + "LEFT JOIN PRODUCTS p ON p.p_id = l.p_id "
                + "ORDER BY s.sl_date, s.sl_invoice_no";
        ArrayList<LineFact> out = new ArrayList<>();
        for (Object[] r : Jdbc.rows(sql)) {
            out.add(new LineFact(Jdbc.text(r[0]), Jdbc.date(r[1]), Jdbc.text(r[2]), Jdbc.text(r[3]),
                    Jdbc.decimal(r[4]), Jdbc.decimal(r[5])));
        }
        return out;
    }
}
