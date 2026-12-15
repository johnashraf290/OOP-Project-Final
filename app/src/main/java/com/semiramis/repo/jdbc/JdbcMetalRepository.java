package com.semiramis.repo.jdbc;

import com.semiramis.model.Metal;
import com.semiramis.repo.MetalRepository;
import java.util.ArrayList;

public class JdbcMetalRepository implements MetalRepository {

    @Override public ArrayList<Metal> findAll() {
        ArrayList<Metal> out = new ArrayList<>();
        for (Object[] r : Jdbc.rows("SELECT m_id,m_name,m_purity_grade,m_fineness,m_sell_per_g,m_buy_per_g,m_effective_date "
                + "FROM METALS ORDER BY m_id")) {
            out.add(new Metal(Jdbc.toInt(r[0]), Jdbc.text(r[1]), Jdbc.text(r[2]), Jdbc.toInt(r[3]),
                    Jdbc.decimal(r[4]), Jdbc.decimal(r[5]), Jdbc.date(r[6])));
        }
        return out;
    }

    static Metal findById(ArrayList<Metal> list, int id) {
        for (Metal m : list) {
            if (m.getId() == id) return m;
        }
        return null;
    }
}
