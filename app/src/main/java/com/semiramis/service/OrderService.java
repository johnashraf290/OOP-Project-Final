package com.semiramis.service;

import com.semiramis.exception.ValidationException;
import com.semiramis.model.Customer;
import com.semiramis.model.CustomizedOrder;
import com.semiramis.model.Employee;
import com.semiramis.model.OrderStatus;
import com.semiramis.model.Product;
import com.semiramis.repo.OrderRepository;
import java.time.LocalDate;
import java.util.ArrayList;

/** Application logic for bespoke workshop orders. */
public class OrderService {
    private final OrderRepository orders;

    public OrderService(OrderRepository orders) { this.orders = orders; }

    public ArrayList<CustomizedOrder> list() { return orders.findAll(); }

    public CustomizedOrder create(Customer customer, String engravedText, LocalDate due,
                                  ArrayList<Product> products, ArrayList<Employee> goldsmiths) {
        if (products == null || products.isEmpty()) throw new ValidationException("Choose at least one product");
        if (goldsmiths == null || goldsmiths.isEmpty()) throw new ValidationException("Assign at least one goldsmith");
        CustomizedOrder o = new CustomizedOrder(0, engravedText, LocalDate.now(), due, OrderStatus.INGOT_CASTING, customer);
        for (Product p : products) o.addProduct(p);
        for (Employee e : goldsmiths) o.assign(e);
        orders.save(o);
        return o;
    }

    /** Moves the order to its next stage, saves it and returns the new stage. */
    public String advance(CustomizedOrder order) {
        String newStage = order.advance();       // may throw InvalidStateTransitionException
        orders.updateStatus(order);
        return newStage;
    }
}
