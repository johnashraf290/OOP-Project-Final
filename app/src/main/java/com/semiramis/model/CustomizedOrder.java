package com.semiramis.model;

import com.semiramis.exception.ValidationException;
import java.time.LocalDate;
import java.util.ArrayList;

/** A bespoke workshop commission, crafted by one or more goldsmiths (M:N) from one or more products (M:N). */
public class CustomizedOrder {
    private int id;
    private final String engravedText;
    private final LocalDate orderDate;
    private final LocalDate dueDate;
    private String status;
    private final Customer customer;                         // Requests (Total)
    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<Employee> craftsmen = new ArrayList<>();

    public CustomizedOrder(int id, String engravedText, LocalDate orderDate, LocalDate dueDate,
                           String status, Customer customer) {
        if (customer == null) throw new ValidationException("An order must belong to a customer");
        if (dueDate.isBefore(orderDate)) throw new ValidationException("Due date cannot be before the order date");
        this.id = id;
        this.engravedText = engravedText;
        this.orderDate = orderDate;
        this.dueDate = dueDate;
        this.status = OrderStatus.check(status);
        this.customer = customer;
    }

    public void addProduct(Product p) { products.add(p); }

    public void assign(Employee e) {
        if (!e.canCraft()) throw new ValidationException(e.getFullName() + " is not a goldsmith");
        if (!craftsmen.contains(e)) craftsmen.add(e);
    }

    /** Move to the next workshop stage and return the new stage. */
    public String advance() {
        if (craftsmen.isEmpty()) throw new ValidationException("Assign at least one goldsmith before advancing the order");
        status = OrderStatus.next(status);
        return status;
    }

    public boolean isOverdue(LocalDate today) { return !OrderStatus.isFinal(status) && today.isAfter(dueDate); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEngravedText() { return engravedText; }
    public LocalDate getOrderDate() { return orderDate; }
    public LocalDate getDueDate() { return dueDate; }
    public String getStatus() { return status; }
    public Customer getCustomer() { return customer; }
    /** A copy, so callers cannot change the order's own list (encapsulation). */
    public ArrayList<Product> getProducts() { return new ArrayList<>(products); }
    public ArrayList<Employee> getCraftsmen() { return new ArrayList<>(craftsmen); }

    @Override public String toString() { return "#" + id + " " + engravedText + " (" + status + ")"; }
}
