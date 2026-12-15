package com.semiramis.repo.jdbc;

import com.semiramis.model.Currency;
import com.semiramis.model.ExchangeRateTable;
import com.semiramis.repo.RateRepository;
import java.util.ArrayList;

public class JdbcRateRepository implements RateRepository {

    @Override public ArrayList<Currency> currencies() {
        ArrayList<Currency> out = new ArrayList<>();
        for (Object[] r : Jdbc.rows("SELECT cu_code, cu_name FROM CURRENCIES ORDER BY cu_code")) {
            out.add(new Currency(Jdbc.text(r[0]), Jdbc.text(r[1])));
        }
        return out;
    }

    /** The newest rate of every currency. */
    @Override public ExchangeRateTable latestRates() {
        String sql = "SELECT cu_code, fx_rate_to_egp FROM ("
                + "    SELECT cu_code, fx_rate_to_egp,"
                + "           ROW_NUMBER() OVER (PARTITION BY cu_code ORDER BY fx_effective_date DESC) AS rn"
                + "    FROM EXCHANGE_RATES) x "
                + "WHERE rn = 1";
        ExchangeRateTable table = new ExchangeRateTable();
        for (Object[] r : Jdbc.rows(sql)) {
            table.put(Jdbc.text(r[0]), Jdbc.decimal(r[1]));
        }
        return table;
    }
}
