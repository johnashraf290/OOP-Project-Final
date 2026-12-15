package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import com.semiramis.repo.ReportRepository;
import com.semiramis.repo.ReportTable;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** Read-only reports; the SQL matches db/03_queries.sql so the DB and Java projects agree. */
public class JdbcReportRepository implements ReportRepository {

    @Override public ReportTable invoiceTotals() {
        return run("SELECT t.sl_invoice_no AS Invoice, t.lines_total AS Subtotal, t.sl_discount AS Discount, "
                + "       t.sl_grand_total AS GrandTotal, "
                + "       ISNULL(SUM(p.py_amount * p.py_exchange_rate),0) AS PaidEGP "
                + "FROM vw_SaleTotals t LEFT JOIN PAYMENTS p ON p.sl_id = t.sl_id "
                + "GROUP BY t.sl_id, t.sl_invoice_no, t.lines_total, t.sl_discount, t.sl_grand_total "
                + "ORDER BY t.sl_id");
    }

    @Override public ReportTable agencyCommissions() {
        return run("SELECT ta.ta_name AS Agency, SUM(t.sl_grand_total) AS Revenue, "
                + "       SUM(t.sl_grand_total) * ta.ta_commission_rate / 100 AS CommissionEGP "
                + "FROM TRAVEL_AGENCIES ta "
                + "JOIN VISITS v ON v.ta_id = ta.ta_id "
                + "JOIN SALES s ON s.v_id = v.v_id "
                + "JOIN vw_SaleTotals t ON t.sl_id = s.sl_id "
                + "GROUP BY ta.ta_name, ta.ta_commission_rate");
    }

    @Override public ReportTable drawerVariances() {
        return run("SELECT ds_id AS Session, cu_code AS Currency, dc_counted_amount AS Counted, "
                + "dc_expected_amount AS Expected, dc_variance AS Variance FROM vw_DrawerVariance ORDER BY ds_id");
    }

    @Override public ReportTable stockValue() {
        return run("SELECT j.j_tag_no AS Tag, m.m_purity_grade AS Purity, n.j_net_metal_weight AS NetGrams, "
                + "       n.j_net_metal_weight * m.m_sell_per_g AS MetalValueEGP "
                + "FROM JEWELRY_ITEMS j "
                + "JOIN METALS m ON m.m_id = j.m_id "
                + "JOIN vw_JewelryNetWeight n ON n.j_id = j.j_id "
                + "WHERE j.j_status = 'In Showcase'");
    }

    /** Runs any SELECT and keeps the column names as headers. */
    private ReportTable run(String sql) {
        Connection c = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            c = Database.getInstance().open();
            st = c.createStatement();
            rs = st.executeQuery(sql);
            ResultSetMetaData md = rs.getMetaData();
            ArrayList<String> headers = new ArrayList<>();
            for (int i = 1; i <= md.getColumnCount(); i++) {
                headers.add(md.getColumnLabel(i));
            }
            ArrayList<String[]> rows = new ArrayList<>();
            while (rs.next()) {
                String[] row = new String[headers.size()];
                for (int i = 0; i < row.length; i++) {
                    row[i] = String.valueOf(rs.getObject(i + 1));
                }
                rows.add(row);
            }
            return new ReportTable(headers, rows);
        } catch (SQLException e) {
            throw new DataAccessException("Report failed: " + e.getMessage(), e);
        } finally {
            Jdbc.close(rs);
            Jdbc.close(st);
            Jdbc.close(c);
        }
    }
}
