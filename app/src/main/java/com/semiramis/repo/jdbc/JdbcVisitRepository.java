package com.semiramis.repo.jdbc;

import com.semiramis.model.TravelAgency;
import com.semiramis.model.Visit;
import com.semiramis.repo.VisitRepository;
import java.util.ArrayList;

public class JdbcVisitRepository implements VisitRepository {

    @Override public ArrayList<Visit> findAll() {
        String sql = "SELECT v.v_id, v.v_date, v.v_nationality, v.v_party_size, "
                + "       a.ta_id, a.ta_name, a.ta_contact_person, a.ta_commission_rate "
                + "FROM VISITS v LEFT JOIN TRAVEL_AGENCIES a ON a.ta_id = v.ta_id "
                + "ORDER BY v.v_date DESC, v.v_id DESC";
        ArrayList<Visit> out = new ArrayList<>();
        for (Object[] r : Jdbc.rows(sql)) {
            TravelAgency agency = null;
            if (r[4] != null) {
                agency = new TravelAgency(Jdbc.toInt(r[4]), Jdbc.text(r[5]), Jdbc.text(r[6]), Jdbc.decimal(r[7]));
            }
            out.add(new Visit(Jdbc.toInt(r[0]), Jdbc.date(r[1]), Jdbc.text(r[2]), Jdbc.toInt(r[3]), agency));
        }
        return out;
    }
}
