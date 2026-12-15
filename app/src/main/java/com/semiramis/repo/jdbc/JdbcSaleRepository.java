package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import com.semiramis.model.Payment;
import com.semiramis.model.Sale;
import com.semiramis.model.SaleLine;
import com.semiramis.repo.SaleRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;

public class JdbcSaleRepository implements SaleRepository {

    @Override public int countAll() {
        return Jdbc.toInt(Jdbc.rows("SELECT COUNT(*) FROM SALES").get(0)[0]);
    }

    /** Sale, lines, payments and the Sold flag are written in ONE transaction: all or nothing. */
    @Override public void save(Sale sale) {
        Connection c = null;
        try {
            c = Jdbc.begin();
            int saleId = Jdbc.insert(c,
                    "INSERT INTO SALES (sl_invoice_no,sl_date,sl_discount,c_id,e_id,v_id) VALUES (?,?,?,?,?,?)",
                    new Object[] { sale.getInvoiceNo(), Timestamp.valueOf(sale.getDate()), sale.getDiscount().getAmount(),
                            sale.getCustomer() == null ? null : sale.getCustomer().getId(),
                            sale.getEmployee().getId(),
                            sale.getVisit() == null ? null : sale.getVisit().getId() });
            for (SaleLine l : sale.getLines()) {
                Jdbc.insert(c, "INSERT INTO SALE_LINES (sll_tag_no,sll_qty,sll_weight_g,sll_applied_rate,sll_making_charge,sl_id,p_id) "
                                + "VALUES (?,?,?,?,?,?,?)",
                        new Object[] { l.getTagNo(), l.getQty(), l.getWeightG(), l.getAppliedRate(), l.getMakingCharge(),
                                saleId, l.getProduct() == null ? null : l.getProduct().getId() });
                if (l.getTagNo() != null) JdbcJewelryRepository.sellIfAvailable(c, l.getTagNo());
            }
            for (Payment p : sale.getPayments()) {
                Jdbc.insert(c, "INSERT INTO PAYMENTS (py_date,py_method,py_amount,py_exchange_rate,sl_id,cu_code) "
                                + "VALUES (?,?,?,?,?,?)",
                        new Object[] { Timestamp.valueOf(p.getDate()), p.getMethod().getLabel(), p.getAmount().getAmount(),
                                p.getExchangeRate(), saleId, p.getAmount().getCurrency() });
            }
            c.commit();
            sale.setId(saleId);
        } catch (SQLException e) {
            Jdbc.rollback(c);
            throw new DataAccessException("Could not save the sale: " + e.getMessage(), e);
        } catch (RuntimeException e) {             // e.g. ItemNotAvailableException from sellIfAvailable
            Jdbc.rollback(c);
            throw e;
        } finally {
            Jdbc.close(c);
        }
    }
}
