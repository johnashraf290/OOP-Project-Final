package com.semiramis.repo;

import com.semiramis.model.Sale;

public interface SaleRepository {
    int countAll();

    /** One transaction: sale + lines + payments. */
    void save(Sale sale);
}
