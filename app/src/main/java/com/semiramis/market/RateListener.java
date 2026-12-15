package com.semiramis.market;

/** Observer: anything that wants to react when the gold rate changes. */
public interface RateListener {
    void rateChanged(RateChange change);
}
