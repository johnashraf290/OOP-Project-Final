package com.semiramis.repo.jdbc;

import com.semiramis.exception.DataAccessException;
import com.semiramis.model.Customer;
import com.semiramis.model.CustomizedOrder;
import com.semiramis.model.Employee;
import com.semiramis.model.Product;
import com.semiramis.repo.OrderRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcOrderRepository implements OrderRepository {

    @Override public ArrayList<CustomizedOrder> findAll() {
        ArrayList<Customer> customers = new JdbcCustomerRepository().findAll();
        ArrayList<Product> products = new JdbcProductRepository().findAll();
        ArrayList<Employee> employees = new JdbcEmployeeRepository().findAll();

        ArrayList<CustomizedOrder> orders = new ArrayList<>();
        for (Object[] r : Jdbc.rows("SELECT co_id,co_engraved_text,co_order_date,co_due_date,co_status,c_id "
                + "FROM CUSTOMIZED_ORDERS ORDER BY co_id")) {
            orders.add(new CustomizedOrder(Jdbc.toInt(r[0]), Jdbc.text(r[1]), Jdbc.date(r[2]), Jdbc.date(r[3]),
                    Jdbc.text(r[4]), JdbcCustomerRepository.findById(customers, Jdbc.toInt(r[5]))));
        }
        for (Object[] r : Jdbc.rows("SELECT co_id, p_id FROM INVOLVES")) {
            CustomizedOrder o = findById(orders, Jdbc.toInt(r[0]));
            Product p = JdbcProductRepository.findById(products, Jdbc.toInt(r[1]));
            if (o != null && p != null) o.addProduct(p);
        }
        for (Object[] r : Jdbc.rows("SELECT co_id, e_id FROM CRAFTS")) {
            CustomizedOrder o = findById(orders, Jdbc.toInt(r[0]));
            Employee e = JdbcEmployeeRepository.findById(employees, Jdbc.toInt(r[1]));
            if (o != null && e != null) o.assign(e);
        }
        return orders;
    }

    private static CustomizedOrder findById(ArrayList<CustomizedOrder> list, int id) {
        for (CustomizedOrder o : list) {
            if (o.getId() == id) return o;
        }
        return null;
    }

    @Override public void save(CustomizedOrder o) {
        Connection c = null;
        try {
            c = Jdbc.begin();
            int id = Jdbc.insert(c,
                    "INSERT INTO CUSTOMIZED_ORDERS (co_engraved_text,co_order_date,co_due_date,co_status,c_id) VALUES (?,?,?,?,?)",
                    new Object[] { o.getEngravedText(), Date.valueOf(o.getOrderDate()), Date.valueOf(o.getDueDate()),
                            o.getStatus(), o.getCustomer().getId() });
            for (Product p : o.getProducts()) {
                Jdbc.update(c, "INSERT INTO INVOLVES (co_id,p_id) VALUES (?,?)", new Object[] { id, p.getId() });
            }
            for (Employee e : o.getCraftsmen()) {
                Jdbc.update(c, "INSERT INTO CRAFTS (e_id,co_id) VALUES (?,?)", new Object[] { e.getId(), id });
            }
            c.commit();
            o.setId(id);
        } catch (SQLException e) {
            Jdbc.rollback(c);
            throw new DataAccessException("Could not save the order: " + e.getMessage(), e);
        } finally {
            Jdbc.close(c);
        }
    }

    @Override public void updateStatus(CustomizedOrder o) {
        Connection c = null;
        try {
            c = Jdbc.begin();
            int n = Jdbc.update(c, "UPDATE CUSTOMIZED_ORDERS SET co_status = ? WHERE co_id = ?",
                    new Object[] { o.getStatus(), o.getId() });
            if (n != 1) throw new DataAccessException("Order not found: " + o.getId());
            c.commit();
        } catch (SQLException e) {
            Jdbc.rollback(c);
            throw new DataAccessException("Could not update the order: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            Jdbc.rollback(c);
            throw e;
        } finally {
            Jdbc.close(c);
        }
    }
}
