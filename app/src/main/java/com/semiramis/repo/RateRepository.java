package com.semiramis.repo;

import com.semiramis.model.Currency;
import com.semiramis.model.ExchangeRateTable;
import java.util.ArrayList;

public interface RateRepository {
    ArrayList<Currency> currencies();

    ExchangeRateTable latestRates();
}
