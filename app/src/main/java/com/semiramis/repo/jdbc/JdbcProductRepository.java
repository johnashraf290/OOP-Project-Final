package com.semiramis.repo.jdbc;

import com.semiramis.model.FixedPriceProduct;
import com.semiramis.model.JewelryProduct;
import com.semiramis.model.Product;
import com.semiramis.repo.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;

public class JdbcProductRepository implements ProductRepository {
    private static final String SELECT =
            "SELECT p_id,p_sku,p_name,p_category,p_base_price,p_price_adj,p_size,p_color FROM PRODUCTS";

    @Override public ArrayList<Product> findAll() {
        return load(SELECT + " ORDER BY p_id", new Object[0]);
    }

    @Override public Product findBySku(String sku) {
        ArrayList<Product> found = load(SELECT + " WHERE p_sku = ?", new Object[] { sku });
        if (found.isEmpty()) return null;
        return found.get(0);
    }

    private ArrayList<Product> load(String sql, Object[] params) {
        ArrayList<Product> out = new ArrayList<>();
        for (Object[] r : Jdbc.rows(sql, params)) {
            out.add(build(Jdbc.toInt(r[0]), Jdbc.text(r[1]), Jdbc.text(r[2]), Jdbc.text(r[3]),
                    Jdbc.decimal(r[4]), Jdbc.decimal(r[5]), Jdbc.text(r[6]), Jdbc.text(r[7])));
        }
        return out;
    }

    /** The category decides which child class of Product is created (upcasting: both are returned as Product). */
    public static Product build(int id, String sku, String name, String category, BigDecimal basePrice,
                                BigDecimal priceAdj, String size, String color) {
        String cat = Product.checkCategory(category);
        if (cat.equals(Product.GOLD_JEWELRY))
            return new JewelryProduct(id, sku, name, cat, basePrice, priceAdj, size, color, JewelryProduct.GOLD_MAKING_RATE);
        if (cat.equals(Product.SILVER))
            return new JewelryProduct(id, sku, name, cat, basePrice, priceAdj, size, color, JewelryProduct.SILVER_MAKING_RATE);
        return new FixedPriceProduct(id, sku, name, cat, basePrice, priceAdj, size, color);
    }

    static Product findById(ArrayList<Product> list, int id) {
        for (Product p : list) {
            if (p.getId() == id) return p;
        }
        return null;
    }
}
