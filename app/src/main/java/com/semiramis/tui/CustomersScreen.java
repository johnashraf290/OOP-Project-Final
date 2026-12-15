package com.semiramis.tui;

import com.semiramis.model.Customer;

/** List customers and add new ones (the Customer class validates, e.g. tourists need a passport). */
final class CustomersScreen extends MenuScreen {

    CustomersScreen(AppContext ctx, Console console) { super(ctx, console); }

    @Override public String title() { return "Customers"; }

    @Override protected String[] options() { return new String[] { "List customers", "Add a customer" }; }

    @Override protected void handle(int choice) {
        if (choice == 1) list();
        else add();
    }

    private void list() {
        TextTable t = new TextTable(new String[] { "Name", "Type", "Nationality", "Phones" });
        for (Customer c : ctx.customers.findAll()) {
            t.addRow(new String[] { c.getFullName(), c.getType(),
                    c.getNationality() == null ? "" : c.getNationality(), String.join(", ", c.getPhones()) });
        }
        t.print(console);
    }

    private void add() {
        String first = console.askRequired("First name");
        String last = console.askRequired("Last name");
        String type = console.choose("Customer type", Customer.TYPES);
        String nationality = console.askOptional("Nationality");
        String passport = console.askOptional("Passport no (required for tourists)");
        String nationalId = console.askOptional("National ID (locals)");
        String phone = console.askOptional("Phone");
        Customer c = new Customer(0, first, last, type, nationality, passport, nationalId);
        if (phone != null) c.addPhone(phone);
        ctx.customers.save(c);
        console.ok("Saved customer " + c.getFullName() + " (" + type + ")");
    }
}
