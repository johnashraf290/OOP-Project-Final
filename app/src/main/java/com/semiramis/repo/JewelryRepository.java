package com.semiramis.repo;

import com.semiramis.model.JewelryItem;

public interface JewelryRepository extends ReadRepository<JewelryItem> {
    /** The item with this tag, or null when there is none. */
    JewelryItem findByTag(String tagNo);

    void updateStatus(JewelryItem item);
}
