package com.semiramis.tui;

import com.semiramis.model.Customer;
import com.semiramis.model.CustomizedOrder;
import com.semiramis.model.Employee;
import com.semiramis.model.OrderStatus;
import com.semiramis.model.Product;
import java.time.LocalDate;
import java.util.ArrayList;

/** Bespoke workshop orders: list them, move one to its next stage, or create a new one. */
final class OrdersScreen extends MenuScreen {

    OrdersScreen(AppContext ctx, Console console) { super(ctx, console); }

    @Override public String title() { return "Custom orders (workshop)"; }

    @Override protected String[] options() {
        return new String[] { "List orders", "Move an order to the next stage", "Create a new order" };
    }

    @Override protected void handle(int choice) {
        switch (choice) {
            case 1:
                print(ctx.orderService.list(), false);
                break;
            case 2:
                advance();
                break;
            case 3:
                create();
                break;
            default:
                break;
        }
    }

    private void print(ArrayList<CustomizedOrder> orders, boolean numbered) {
        TextTable t = new TextTable(new String[] { "Order", "Customer", "Engraving", "Due", "Stage", "Goldsmiths", "Overdue?" });
        for (CustomizedOrder o : orders) {
            String smiths = "";
            for (Employee e : o.getCraftsmen()) {
                smiths += (smiths.isEmpty() ? "" : ", ") + e.getFirstName();
            }
            t.addRow(new String[] { "#" + o.getId(), o.getCustomer().getFullName(), String.valueOf(o.getEngravedText()),
                    o.getDueDate().toString(), o.getStatus(), smiths, o.isOverdue(LocalDate.now()) ? "YES" : "" });
        }
        if (numbered) t.numbered();
        t.print(console);
    }

    private void advance() {
        ArrayList<CustomizedOrder> open = new ArrayList<>();
        for (CustomizedOrder o : ctx.orderService.list()) {
            if (!OrderStatus.isFinal(o.getStatus())) open.add(o);
        }
        if (open.isEmpty()) {
            console.warn("Every order is already Ready.");
            return;
        }
        print(open, true);
        int n = console.askInt("Row number of the order to move forward (0 to cancel)", 0, open.size());
        if (n == 0) return;
        CustomizedOrder order = open.get(n - 1);
        String from = order.getStatus();
        String to = ctx.orderService.advance(order);
        console.ok("Order #" + order.getId() + " moved: " + from + " -> " + to);
        if (OrderStatus.isFinal(to)) {
            console.println(console.bold(console.green("*** Order #" + order.getId() + " (" + order.getEngravedText()
                    + ") is READY. Call " + order.getCustomer().getFullName() + ". ***")));
        }
    }

    private void create() {
        Customer customer = console.choose("Customer", ctx.customers.findAll(), null);
        String engraved = console.askOptional("Engraved text");
        LocalDate due = console.askDate("Due date", LocalDate.now().plusDays(7));
        ArrayList<Product> products = console.chooseMany("Products", ctx.products.findAll());
        ArrayList<Employee> goldsmiths = new ArrayList<>();
        for (Employee e : ctx.employees.findAll()) {
            if (e.canCraft()) goldsmiths.add(e);
        }
        ArrayList<Employee> smiths = console.chooseMany("Goldsmiths", goldsmiths);
        CustomizedOrder o = ctx.orderService.create(customer, engraved == null ? "" : engraved, due, products, smiths);
        console.ok("Created order #" + o.getId() + " for " + customer.getFullName() + ", due " + due);
    }
}
