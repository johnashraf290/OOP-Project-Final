package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import com.semiramis.exception.ItemNotAvailableException;
import com.semiramis.model.ItemStone;
import com.semiramis.model.JewelryItem;
import com.semiramis.model.Metal;
import com.semiramis.model.Product;
import com.semiramis.repo.JewelryRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcJewelryRepository implements JewelryRepository {
    private static final String SELECT =
            "SELECT j_id,j_tag_no,j_hallmark_no,j_gross_weight,j_status,p_id,m_id FROM JEWELRY_ITEMS";

    @Override public ArrayList<JewelryItem> findAll() { return load("", new Object[0]); }

    @Override public JewelryItem findByTag(String tagNo) {
        ArrayList<JewelryItem> found = load(" WHERE j_tag_no = ?", new Object[] { tagNo });
        if (found.isEmpty()) return null;
        return found.get(0);
    }

    private ArrayList<JewelryItem> load(String where, Object[] params) {
        ArrayList<Product> products = new JdbcProductRepository().findAll();
        ArrayList<Metal> metals = new JdbcMetalRepository().findAll();
        ArrayList<JewelryItem> items = new ArrayList<>();
        for (Object[] r : Jdbc.rows(SELECT + where + " ORDER BY j_id", params)) {
            items.add(new JewelryItem(Jdbc.toInt(r[0]), Jdbc.text(r[1]), Jdbc.text(r[2]), Jdbc.decimal(r[3]),
                    Jdbc.text(r[4]), JdbcProductRepository.findById(products, Jdbc.toInt(r[5])),
                    JdbcMetalRepository.findById(metals, Jdbc.toInt(r[6]))));
        }
        for (Object[] r : Jdbc.rows("SELECT st_id,st_name,st_carat_weight,st_clarity,st_color,j_id FROM ITEM_STONES")) {
            JewelryItem item = findById(items, Jdbc.toInt(r[5]));
            if (item != null) {
                item.addStone(new ItemStone(Jdbc.toInt(r[0]), Jdbc.text(r[1]), Jdbc.decimal(r[2]),
                        Jdbc.text(r[3]), Jdbc.text(r[4])));
            }
        }
        return items;
    }

    private static JewelryItem findById(ArrayList<JewelryItem> list, int id) {
        for (JewelryItem i : list) {
            if (i.getId() == id) return i;
        }
        return null;
    }

    @Override public void updateStatus(JewelryItem item) {
        Connection c = null;
        try {
            c = Jdbc.begin();
            int n = Jdbc.update(c, "UPDATE JEWELRY_ITEMS SET j_status = ? WHERE j_tag_no = ?",
                    new Object[] { item.getStatus(), item.getTagNo() });
            if (n != 1) throw new DataAccessException("Jewelry item not found: " + item.getTagNo());
            c.commit();
        } catch (SQLException e) {
            Jdbc.rollback(c);
            throw new DataAccessException("Could not update the item: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            Jdbc.rollback(c);
            throw e;
        } finally {
            Jdbc.close(c);
        }
    }

    /** Guard used inside the sale transaction: only an In Showcase item can become Sold. */
    static void sellIfAvailable(Connection c, String tagNo) throws SQLException {
        int n = Jdbc.update(c, "UPDATE JEWELRY_ITEMS SET j_status = 'Sold' WHERE j_tag_no = ? AND j_status = 'In Showcase'",
                new Object[] { tagNo });
        if (n != 1) throw new ItemNotAvailableException("Item " + tagNo + " is no longer available");
    }
}
