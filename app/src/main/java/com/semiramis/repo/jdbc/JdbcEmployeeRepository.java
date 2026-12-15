package com.semiramis.repo.jdbc;

import com.semiramis.model.Employee;
import com.semiramis.repo.EmployeeRepository;
import java.util.ArrayList;

public class JdbcEmployeeRepository implements EmployeeRepository {

    @Override public ArrayList<Employee> findAll() {
        ArrayList<Object[]> rows = Jdbc.rows(
                "SELECT e_id,e_first_name,e_second_name,e_ssn,e_role,e_salary,supervisor_id FROM EMPLOYEES ORDER BY e_id");
        ArrayList<Employee> built = new ArrayList<>();
        for (Object[] r : rows) {
            build(r, rows, built);
        }
        for (Object[] r : Jdbc.rows("SELECT e_id, e_phone_number FROM EMPLOYEE_PHONES")) {
            Employee e = findById(built, Jdbc.toInt(r[0]));
            if (e != null) e.addPhone(Jdbc.text(r[1]));
        }
        return built;
    }

    /**
     * Recursion: an employee needs its supervisor object first, so we build the supervisor
     * (and the supervisor's supervisor ...) before the employee itself.
     */
    private Employee build(Object[] r, ArrayList<Object[]> rows, ArrayList<Employee> built) {
        int id = Jdbc.toInt(r[0]);
        Employee done = findById(built, id);
        if (done != null) return done;                                  // base case: already built

        Integer supervisorId = Jdbc.toInteger(r[6]);
        Employee boss = null;
        if (supervisorId != null) {
            boss = build(rowWithId(rows, supervisorId), rows, built);  // recursive call
        }
        Employee e = new Employee(id, Jdbc.text(r[1]), Jdbc.text(r[2]), Jdbc.text(r[3]), Jdbc.text(r[4]),
                Jdbc.decimal(r[5]), boss);
        built.add(e);
        return e;
    }

    private static Object[] rowWithId(ArrayList<Object[]> rows, int id) {
        for (Object[] r : rows) {
            if (Jdbc.toInt(r[0]) == id) return r;
        }
        return null;
    }

    static Employee findById(ArrayList<Employee> list, int id) {
        for (Employee e : list) {
            if (e.getId() == id) return e;
        }
        return null;
    }
}
