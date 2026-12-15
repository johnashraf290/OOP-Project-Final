package com.semiramis.repo;

import com.semiramis.model.Product;

public interface ProductRepository extends ReadRepository<Product> {
    /** The product with this SKU, or null when there is none. */
    Product findBySku(String sku);
}
