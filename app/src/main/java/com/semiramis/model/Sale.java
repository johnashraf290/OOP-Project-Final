package com.semiramis.model;

import com.semiramis.exception.InvalidPaymentException;
import com.semiramis.exception.ValidationException;
import com.semiramis.pricing.DiscountPolicy;
import java.time.LocalDateTime;
import java.util.ArrayList;

/** An invoice. Owns its lines and payments (aggregation root). */
public class Sale {
    /** Rounding slack so a foreign-currency payment can settle an EGP invoice. */
    public static final Money TOLERANCE = Money.egp("1.00");

    private int id;
    private final String invoiceNo;
    private final LocalDateTime date;
    private final Employee employee;     // Processes (Total)
    private final Customer customer;     // Transacts (Partial - walk-ins allowed)
    private final Visit visit;           // Generates (Partial)
    private final ArrayList<SaleLine> lines = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();
    private Money discount = Money.zeroEgp();
    private boolean priceLocked;         // becomes true with the first payment

    public Sale(String invoiceNo, Employee employee, Customer customer, Visit visit) {
        if (invoiceNo == null || invoiceNo.isBlank()) throw new ValidationException("Invoice number is required");
        if (employee == null) throw new ValidationException("Every sale is processed by an employee");
        this.invoiceNo = invoiceNo;
        this.employee = employee;
        this.customer = customer;
        this.visit = visit;
        this.date = LocalDateTime.now();
    }

    public void addLine(SaleLine line) { lines.add(line); }
    public void removeLine(SaleLine line) { lines.remove(line); }

    public Money subtotal() {
        Money total = Money.zeroEgp();
        for (SaleLine line : lines) {
            total = total.plus(line.lineTotal());
        }
        return total;
    }

    public void applyDiscount(DiscountPolicy policy) {
        Money d = policy.discountFor(this);
        discount = d.compareTo(subtotal()) > 0 ? subtotal() : d;
    }

    /** Derived: subtotal minus discount (never stored). */
    public Money grandTotal() { return subtotal().minus(discount); }

    public Money paidEgp() {
        Money total = Money.zeroEgp();
        for (Payment p : payments) {
            total = total.plus(p.amountInEgp());
        }
        return total;
    }

    public Money balanceDue() { return grandTotal().minus(paidEgp()); }
    public boolean isSettled() { return !lines.isEmpty() && balanceDue().compareTo(TOLERANCE) <= 0; }

    public void addPayment(Payment p) {
        if (lines.isEmpty()) throw new InvalidPaymentException("Add at least one line before taking payment");
        Money after = paidEgp().plus(p.amountInEgp());
        if (after.compareTo(grandTotal().plus(TOLERANCE)) > 0)
            throw new InvalidPaymentException("Payment exceeds the balance due (" + balanceDue() + ")");
        payments.add(p);
        priceLocked = true;
    }

    public boolean isPriceLocked() { return priceLocked; }

    /** Swap one line for a re-quoted copy. Refused once the customer has started paying. */
    public void replaceLine(int index, SaleLine fresh) {
        if (priceLocked) throw new ValidationException("Prices are locked: payment has started on " + invoiceNo);
        lines.set(index, fresh);
    }

    /** Agency commission earned on this sale (zero for walk-ins and independent groups). */
    public Money agencyCommission() {
        if (visit == null || visit.getAgency() == null) return Money.zeroEgp();
        return grandTotal().times(visit.getAgency().getCommissionRate().movePointLeft(2));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getInvoiceNo() { return invoiceNo; }
    public LocalDateTime getDate() { return date; }
    public Employee getEmployee() { return employee; }
    public Customer getCustomer() { return customer; }
    public Visit getVisit() { return visit; }
    public Money getDiscount() { return discount; }
    public ArrayList<SaleLine> getLines() { return new ArrayList<>(lines); }
    public ArrayList<Payment> getPayments() { return new ArrayList<>(payments); }
}
