package com.semiramis.repo;

import com.semiramis.model.CustomizedOrder;

public interface OrderRepository extends ReadRepository<CustomizedOrder> {
    /** Inserts the order and its INVOLVES and CRAFTS rows. */
    void save(CustomizedOrder order);

    void updateStatus(CustomizedOrder order);
}
