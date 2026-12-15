package com.semiramis.tui;

import com.semiramis.exception.ValidationException;
import com.semiramis.market.RateChange;
import com.semiramis.market.RateListener;
import com.semiramis.model.Currency;
import com.semiramis.model.Customer;
import com.semiramis.model.Employee;
import com.semiramis.model.Payment;
import com.semiramis.model.PaymentMethod;
import com.semiramis.model.Sale;
import com.semiramis.model.SaleLine;
import com.semiramis.model.Visit;
import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * The point-of-sale screen: start an invoice, scan items, take payments in any currency, check out,
 * then print the receipt and certificates. The screen is also an Observer of the gold feed: the open
 * invoice re-prices itself on the rate thread, so every access to it is inside synchronized (lock).
 */
final class SalesScreen extends MenuScreen implements RateListener {
    private final Object lock = new Object();
    private Sale sale;                           // the open invoice, or null
    private Sale lastSale;                       // the invoice that was just saved, for printing
    private boolean repriced;                    // the live rate moved the open invoice since it was last shown
    private boolean activeMenu;                  // which of the two menus is on screen

    SalesScreen(AppContext ctx, Console console) {
        super(ctx, console);
        ctx.goldFeed.addListener(this);          // a class can extend one class AND implement interfaces
    }

    /** Runs on the rate thread every time the gold rate moves. */
    @Override public void rateChanged(RateChange change) {
        synchronized (lock) {
            if (sale != null && ctx.saleService.repriceOpenLines(sale)) repriced = true;
        }
    }

    @Override public String title() { return "New sale (point of sale)"; }

    @Override protected void beforeMenu() {
        synchronized (lock) {
            activeMenu = sale != null;
            if (activeMenu) printInvoice();
        }
    }

    @Override protected String backLabel() {
        return activeMenu ? "Back to main menu (the sale stays open)" : "Back to main menu";
    }

    @Override protected String[] options() {
        if (activeMenu) {
            return new String[] {
                    "Add jewelry by tag (e.g. TAG-0001)",
                    "Add souvenir by SKU (e.g. PP-SCRL-006)",
                    "Remove a line",
                    "Add a payment",
                    "Checkout and save invoice",
                    "Refresh (see the latest gold rate)",
                    "Cancel this sale" };
        }
        if (lastSale == null) return new String[] { "Start a new sale" };
        return new String[] {
                "Start a new sale",
                "Print receipt (PDF) for " + lastSale.getInvoiceNo(),
                "Print certificates (PDF) for " + lastSale.getInvoiceNo() };
    }

    @Override protected void handle(int choice) {
        if (!activeMenu) {
            if (choice == 1) startSale();
            else if (choice == 2) showPdf(ctx.documents.saveReceipt(lastSale, outputFolder()));
            else showPdf(ctx.documents.saveCertificates(lastSale, outputFolder()));
            return;
        }
        switch (choice) {
            case 1:
                addJewelry();
                break;
            case 2:
                addSouvenir();
                break;
            case 3:
                removeLine();
                break;
            case 4:
                pay();
                break;
            case 5:
                checkout();
                break;
            case 7:
                cancel();
                break;
            default:
                break;                            // 6 = refresh: the menu loop prints the invoice again
        }
    }

    private void startSale() {
        Employee cashier = console.choose("Cashier", ctx.employees.findAll(), null);
        Customer customer = console.choose("Customer", ctx.customers.findAll(), "Walk-in (no customer)");
        Visit visit = console.choose("Tour visit", ctx.visits.findAll(), "No tour visit");
        Sale s = ctx.saleService.startSale(cashier, customer, visit);
        synchronized (lock) {
            sale = s;
            repriced = false;
        }
        console.ok("Started invoice " + s.getInvoiceNo());
    }

    private void addJewelry() {
        String tag = console.askRequired("Jewelry tag");
        synchronized (lock) {
            ctx.saleService.addJewelryLine(sale, tag);
        }
        console.ok("Added " + tag.toUpperCase());
    }

    private void addSouvenir() {
        String sku = console.askRequired("Souvenir SKU");
        int qty = console.askInt("Quantity", 1, 99, 1);
        synchronized (lock) {
            ctx.saleService.addProductLine(sale, sku, qty);
        }
        console.ok("Added " + qty + " x " + sku.toUpperCase());
    }

    private void removeLine() {
        int count;
        synchronized (lock) {
            count = sale.getLines().size();
        }
        if (count == 0) throw new ValidationException("The invoice has no lines yet");
        int n = console.askInt("Line number to remove (0 to cancel)", 0, count);
        if (n == 0) return;
        synchronized (lock) {
            ArrayList<SaleLine> now = sale.getLines();
            if (n > now.size()) throw new ValidationException("That line no longer exists");
            ctx.saleService.removeLine(sale, now.get(n - 1));
        }
        console.ok("Line " + n + " removed");
    }

    private void pay() {
        String method = console.choose("Pay with", PaymentMethod.LABELS);
        Currency currency = console.choose("Currency", ctx.rates.currencies(), null);
        BigDecimal amount = console.askDecimal("Amount in " + currency.getCode());
        synchronized (lock) {
            ctx.saleService.pay(sale, method, currency.getCode(), amount);
        }
        console.ok("Payment added - prices are now locked");
    }

    private void checkout() {
        Sale saved;
        synchronized (lock) {
            ctx.saleService.checkout(sale);
            saved = sale;
            sale = null;
        }
        lastSale = saved;
        console.ok("Invoice " + saved.getInvoiceNo() + " saved.");
        console.println("You can now print the receipt and the certificates from this screen.");
    }

    private void cancel() {
        if (!console.confirm("Discard the open invoice? Nothing has been saved yet")) return;
        synchronized (lock) {
            sale = null;
        }
        console.ok("Sale cancelled");
    }

    /** Called with the lock already held (from beforeMenu). */
    private void printInvoice() {
        console.println(console.bold("Invoice " + sale.getInvoiceNo())
                + "   cashier: " + sale.getEmployee().getFullName()
                + "   customer: " + (sale.getCustomer() == null ? "walk-in" : sale.getCustomer().getFullName())
                + (sale.getVisit() == null ? "" : "   visit: " + sale.getVisit()));
        if (repriced) {
            console.println(console.yellow("  Prices moved with the live gold rate."));
            repriced = false;
        }
        TextTable t = new TextTable(new String[] { "Product", "Tag", "Qty", "Weight (g)", "Rate/g", "Line total" });
        for (SaleLine l : sale.getLines()) {
            t.addRow(new String[] {
                    l.getProduct() == null ? "-" : l.getProduct().getName(),
                    l.getTagNo() == null ? "" : l.getTagNo(),
                    String.valueOf(l.getQty()),
                    l.getWeightG().toPlainString(),
                    l.getAppliedRate().toPlainString(),
                    l.lineTotal().toString() });
        }
        t.numbered().print(console);
        if (!sale.getPayments().isEmpty()) {
            console.println(console.bold("Payments"));
            for (Payment p : sale.getPayments()) {
                console.println("  " + p.getMethod().getLabel() + ": " + p.getAmount() + "  (= " + p.amountInEgp() + ")");
            }
        }
        console.println(String.format("  %-12s %s", "Subtotal", sale.subtotal()));
        console.println(String.format("  %-12s %s", "Discount", sale.getDiscount()));
        console.println(console.bold(String.format("  %-12s %s", "Grand total", sale.grandTotal())));
        console.println(String.format("  %-12s %s", "Paid (EGP)", sale.paidEgp()));
        console.println(String.format("  %-12s %s", "Balance due", sale.balanceDue()));
        console.println(console.dim(sale.isPriceLocked() ? "  Prices locked - payment has started"
                : "  Prices follow the live gold rate"));
    }

    /** PDFs go to a folder in the user's home directory so the cashier always knows where to find them. */
    private static File outputFolder() {
        return new File(System.getProperty("user.home"), "Semiramis" + File.separator + "documents");
    }

    private void showPdf(File file) {
        console.ok("Saved " + file.getAbsolutePath());
        if (!console.confirm("Open it in the default PDF viewer?")) return;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN))
                Desktop.getDesktop().open(file);
            else console.warn("This system cannot open files from Java; open the file above by hand.");
        } catch (Exception e) {
            console.warn("Could not open the PDF (" + e.getMessage() + "); open the file above by hand.");
        }
    }
}
