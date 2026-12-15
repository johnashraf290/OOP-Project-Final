package com.semiramis.document;


import com.semiramis.model.ExchangeRateTable;
import com.semiramis.model.Money;
import com.semiramis.model.Payment;
import com.semiramis.model.Sale;
import com.semiramis.model.SaleLine;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/** The customer's receipt: invoice header, itemised lines with weight and gram rate, totals, payments. */
public class ReceiptDocument extends DocumentTemplate {
    private static final double LEFT = 40;
    private static final double RIGHT = 555;
    private static final double TOP = PdfWriter.A4_HEIGHT;
    // x positions of the table columns
    private static final double X_NO = 40;
    private static final double X_ITEM = 62;
    private static final double X_QTY = 345;
    private static final double X_WEIGHT = 410;
    private static final double X_RATE = 480;
    private static final double X_AMOUNT = RIGHT;
    private static final double ROW = 17;
    private static final double ITEM_WIDTH = 270;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Sale sale;
    private final ExchangeRateTable indicativeRates;     // optional: used only for the "other currencies" line

    public ReceiptDocument(Sale sale, ExchangeRateTable indicativeRates) {
        this.sale = sale;
        this.indicativeRates = indicativeRates;
    }

    @Override protected String title() { return "Receipt " + sale.getInvoiceNo(); }

    @Override protected void build(PdfWriter pdf) {
        int pageNo = 1;
        PdfPage page = pdf.newPage();
        double y = letterhead(page, "RECEIPT");
        y = invoiceInfo(page, y);
        y = tableHeader(page, y);

        int n = 1;
        for (SaleLine l : sale.getLines()) {
            if (y < 200) {                                  // not enough room: continue on a fresh page
                footer(page, pageNo++);
                page = pdf.newPage();
                y = letterhead(page, "RECEIPT (continued)");
                y = tableHeader(page, y);
            }
            y = row(page, y, n++, l);
        }
        double needed = 150 + 14 * sale.getPayments().size();
        if (y < needed + 70) {
            footer(page, pageNo++);
            page = pdf.newPage();
            y = letterhead(page, "RECEIPT (continued)");
        }
        totals(page, y);
        footer(page, pageNo);
    }

    // ---- sections --------------------------------------------------------------------------------

    static double letterhead(PdfPage page, String right) {
        page.fillRect(0, TOP - 78, PdfWriter.A4_WIDTH, 78, PdfColor.GOLD);
        page.text(LEFT, TOP - 40, PdfFont.BOLD, 22, PdfColor.WHITE, "SEMIRAMIS 1 BAZAAR");
        page.text(LEFT, TOP - 58, PdfFont.REGULAR, 9, PdfColor.WHITE, "Luxor, Egypt  |  Gold, silver, alabaster and papyrus");
        page.textRight(RIGHT, TOP - 44, PdfFont.BOLD, 16, PdfColor.WHITE, right);
        return TOP - 105;
    }

    private double invoiceInfo(PdfPage page, double y) {
        String customer = sale.getCustomer() == null ? "Walk-in customer" : sale.getCustomer().getFullName();
        String type = sale.getCustomer() == null ? "-" : sale.getCustomer().describe();
        String group = sale.getVisit() == null ? "-"
                : (sale.getVisit().getAgency() == null ? "Independent" : sale.getVisit().getAgency().getName())
                  + ", " + sale.getVisit().getNationality() + " party of " + sale.getVisit().getPartySize();
        String[][] left = {{"Invoice", sale.getInvoiceNo()}, {"Date", sale.getDate().format(WHEN)},
                {"Cashier", sale.getEmployee().getFullName()}};
        String[][] right = {{"Customer", customer}, {"Type", type}, {"Tour group", group}};
        for (int i = 0; i < 3; i++) {
            double yy = y - i * 15;
            page.text(LEFT, yy, PdfFont.REGULAR, 8.5, PdfColor.GREY, left[i][0]);
            page.text(LEFT + 62, yy, PdfFont.BOLD, 9.5, PdfColor.INK, left[i][1]);
            page.text(300, yy, PdfFont.REGULAR, 8.5, PdfColor.GREY, right[i][0]);
            page.text(362, yy, PdfFont.BOLD, 9.5, PdfColor.INK, PdfFont.BOLD.fit(right[i][1], 9.5, RIGHT - 362));
        }
        return y - 52;
    }

    private double tableHeader(PdfPage page, double y) {
        page.fillRect(LEFT, y - 5, RIGHT - LEFT, 18, PdfColor.PALE);
        double base = y;
        page.text(X_NO, base, PdfFont.BOLD, 8.5, PdfColor.INK, "#");
        page.text(X_ITEM, base, PdfFont.BOLD, 8.5, PdfColor.INK, "ITEM");
        page.textRight(X_QTY, base, PdfFont.BOLD, 8.5, PdfColor.INK, "QTY");
        page.textRight(X_WEIGHT, base, PdfFont.BOLD, 8.5, PdfColor.INK, "WEIGHT (g)");
        page.textRight(X_RATE, base, PdfFont.BOLD, 8.5, PdfColor.INK, "RATE / g");
        page.textRight(X_AMOUNT, base, PdfFont.BOLD, 8.5, PdfColor.INK, "AMOUNT (EGP)");
        return y - 22;
    }

    private double row(PdfPage page, double y, int no, SaleLine l) {
        String name = l.getProduct() == null ? "-" : l.getProduct().getName();
        if (l.getTagNo() != null) name += "  [" + l.getTagNo() + "]";
        boolean byWeight = l.isWeightPriced();
        page.text(X_NO, y, PdfFont.REGULAR, 9.5, PdfColor.GREY, String.valueOf(no));
        page.text(X_ITEM, y, PdfFont.REGULAR, 9.5, PdfColor.INK, PdfFont.REGULAR.fit(name, 9.5, ITEM_WIDTH));
        page.textRight(X_QTY, y, PdfFont.REGULAR, 9.5, PdfColor.INK, String.valueOf(l.getQty()));
        page.textRight(X_WEIGHT, y, PdfFont.REGULAR, 9.5, PdfColor.INK, byWeight ? l.getWeightG().setScale(3, RoundingMode.HALF_UP).toPlainString() : "-");
        page.textRight(X_RATE, y, PdfFont.REGULAR, 9.5, PdfColor.INK, byWeight ? money(l.getAppliedRate()) : "-");
        page.textRight(X_AMOUNT, y, PdfFont.BOLD, 9.5, PdfColor.INK, money(l.lineTotal().getAmount()));
        page.line(LEFT, y - 6, RIGHT, y - 6, 0.4, PdfColor.RULE);
        return y - ROW;
    }

    private void totals(PdfPage page, double y) {
        y -= 8;
        y = pair(page, y, "Subtotal", money(sale.subtotal().getAmount()), false);
        y = pair(page, y, "Discount", "- " + money(sale.getDiscount().getAmount()), false);
        page.line(380, y + 10, RIGHT, y + 10, 0.8, PdfColor.GOLD);
        y = pair(page, y - 2, "TOTAL (EGP)", money(sale.grandTotal().getAmount()), true);
        y -= 6;

        page.text(LEFT, y, PdfFont.BOLD, 9, PdfColor.INK, "PAYMENTS");
        y -= 15;
        for (Payment p : sale.getPayments()) {
            page.text(LEFT, y, PdfFont.REGULAR, 9.5, PdfColor.INK, p.getMethod().getLabel());
            page.textRight(300, y, PdfFont.REGULAR, 9.5, PdfColor.INK, money(p.getAmount().getAmount()) + " " + p.getAmount().getCurrency());
            page.textRight(420, y, PdfFont.REGULAR, 9, PdfColor.GREY, "@ " + plainRate(p.getExchangeRate()));
            page.textRight(RIGHT, y, PdfFont.BOLD, 9.5, PdfColor.INK, money(p.amountInEgp().getAmount()) + " EGP");
            y -= 14;
        }
        y -= 4;
        y = pair(page, y, "Paid (EGP)", money(sale.paidEgp().getAmount()), false);
        y = pair(page, y, "Balance due", money(sale.balanceDue().getAmount()), false);

        if (indicativeRates != null) {
            StringBuilder sb = new StringBuilder("Total in other currencies (today's rates, for information): ");
            ArrayList<String> codes = sortedCodes(indicativeRates.getCodes());
            for (String code : codes) {
                if (Money.EGP.equals(code)) continue;
                sb.append(code).append(' ').append(money(indicativeRates.fromEgp(sale.grandTotal(), code).getAmount())).append("   ");
            }
            page.text(LEFT, y - 14, PdfFont.REGULAR, 8.5, PdfColor.GREY, sb.toString().trim());
        }
    }

    /** Alphabetical order (simple bubble sort) so the line always looks the same. */
    private static ArrayList<String> sortedCodes(ArrayList<String> codes) {
        for (int i = 0; i < codes.size() - 1; i++) {
            for (int j = 0; j < codes.size() - 1 - i; j++) {
                if (codes.get(j).compareTo(codes.get(j + 1)) > 0) {
                    String tmp = codes.get(j);
                    codes.set(j, codes.get(j + 1));
                    codes.set(j + 1, tmp);
                }
            }
        }
        return codes;
    }

    /** 48.5 -> "48.50", 1 -> "1.00", 48.123456 -> "48.123456": at least two decimals, no trailing noise. */
    private static String plainRate(BigDecimal rate) {
        BigDecimal r = rate.stripTrailingZeros();
        return (r.scale() < 2 ? r.setScale(2) : r).toPlainString();
    }

    private double pair(PdfPage page, double y, String label, String value, boolean strong) {
        PdfFont f = strong ? PdfFont.BOLD : PdfFont.REGULAR;
        double size = strong ? 12 : 9.5;
        page.textRight(470, y, f, size, PdfColor.GREY, label);
        page.textRight(RIGHT, y, f, size, strong ? PdfColor.GOLD : PdfColor.INK, value);
        return y - (strong ? 20 : 14);
    }

    private void footer(PdfPage page, int pageNo) {
        page.line(LEFT, 62, RIGHT, 62, 0.6, PdfColor.RULE);
        page.text(LEFT, 48, PdfFont.REGULAR, 7.5, PdfColor.GREY,
                "Gold and silver are priced by net metal weight at the gram rate of the day, plus the making charge.");
        page.text(LEFT, 38, PdfFont.REGULAR, 7.5, PdfColor.GREY,
                "Keep this receipt together with the certificate of authenticity of each piece.");
        page.textRight(RIGHT, 38, PdfFont.REGULAR, 7.5, PdfColor.GREY, "Page " + pageNo + "  -  Thank you / Shukran");
    }
}
