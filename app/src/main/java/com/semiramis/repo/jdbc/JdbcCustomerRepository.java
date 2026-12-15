package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import com.semiramis.model.Customer;
import com.semiramis.repo.CustomerRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcCustomerRepository implements CustomerRepository {

    @Override public ArrayList<Customer> findAll() {
        ArrayList<Customer> list = new ArrayList<>();
        for (Object[] r : Jdbc.rows("SELECT c_id,c_first_name,c_last_name,c_type,c_nationality,c_passport_no,c_national_id "
                + "FROM CUSTOMERS ORDER BY c_id")) {
            list.add(new Customer(Jdbc.toInt(r[0]), Jdbc.text(r[1]), Jdbc.text(r[2]), Jdbc.text(r[3]),
                    Jdbc.text(r[4]), Jdbc.text(r[5]), Jdbc.text(r[6])));
        }
        for (Object[] r : Jdbc.rows("SELECT c_id, c_phone_number FROM CUSTOMER_PHONES")) {
            Customer c = findById(list, Jdbc.toInt(r[0]));
            if (c != null) c.addPhone(Jdbc.text(r[1]));
        }
        return list;
    }

    static Customer findById(ArrayList<Customer> list, int id) {
        for (Customer c : list) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    @Override public Customer save(Customer c) {
        Connection con = null;
        int newId;
        try {
            con = Jdbc.begin();
            newId = Jdbc.insert(con,
                    "INSERT INTO CUSTOMERS (c_first_name,c_last_name,c_type,c_nationality,c_passport_no,c_national_id) "
                            + "VALUES (?,?,?,?,?,?)",
                    new Object[] { c.getFirstName(), c.getLastName(), c.getType(), c.getNationality(),
                            c.getPassportNo(), c.getNationalId() });
            for (String p : c.getPhones()) {
                Jdbc.update(con, "INSERT INTO CUSTOMER_PHONES (c_id,c_phone_number) VALUES (?,?)", new Object[] { newId, p });
            }
            con.commit();
        } catch (SQLException e) {
            Jdbc.rollback(con);
            throw new DataAccessException("Could not save the customer: " + e.getMessage(), e);
        } finally {
            Jdbc.close(con);
        }
        Customer saved = new Customer(newId, c.getFirstName(), c.getLastName(), c.getType(),
                c.getNationality(), c.getPassportNo(), c.getNationalId());
        for (String p : c.getPhones()) saved.addPhone(p);
        return saved;
    }
}
