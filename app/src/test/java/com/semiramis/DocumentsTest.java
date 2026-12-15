package com.semiramis;

import static org.junit.jupiter.api.Assertions.*;

import com.semiramis.document.Certificate;
import com.semiramis.document.CertificateDocument;
import com.semiramis.document.PdfColor;
import com.semiramis.document.PdfFont;
import com.semiramis.document.PdfWriter;
import com.semiramis.exception.ValidationException;
import com.semiramis.model.Sale;
import com.semiramis.service.DocumentService;
import com.semiramis.service.SaleService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class DocumentsTest {

    private static String text(byte[] pdf) { return new String(pdf, StandardCharsets.ISO_8859_1); }

    /** A paid invoice with one gold ring (tag TAG-0001) and two papyrus scrolls. */
    private static Sale paidSale(TestData.FakeStore store, SaleService svc) {
        Sale sale = svc.startSale(TestData.cashier(), TestData.tourist(), null);
        svc.addJewelryLine(sale, "TAG-0001");
        svc.addProductLine(sale, "PP-SCRL-006", 2);
        svc.pay(sale, "Cash", "USD", new BigDecimal("300"));
        svc.pay(sale, "Cash", "EGP", sale.balanceDue().getAmount());
        svc.checkout(sale);
        return sale;
    }

    @Test void receiptIsAWellFormedPdfWithTheInvoiceFigures() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = paidSale(store, svc);
        byte[] pdf = new DocumentService(store.jewelry, store.rateRepo).receipt(sale).render();
        String s = text(pdf);
        assertTrue(s.startsWith("%PDF-1.4"));
        assertTrue(s.endsWith("%%EOF\n"));
        assertTrue(s.contains(sale.getInvoiceNo()));
        assertTrue(s.contains("27,706.88"), "grand total missing");               // 26,906.88 ring + 800 scrolls
        assertTrue(s.contains("Cartouche Gold Ring"));
        assertTrue(s.contains("TAG-0001"));
        assertTrue(s.contains("Hans Becker"));
    }

    @Test void crossReferenceTablePointsAtEveryObject() {
        TestData.FakeStore store = new TestData.FakeStore();
        Sale sale = paidSale(store, store.service());
        String s = text(new DocumentService(store.jewelry, store.rateRepo).receipt(sale).render());
        int sx = s.lastIndexOf("startxref\n") + "startxref\n".length();
        int xrefAt = Integer.parseInt(s.substring(sx, s.indexOf('\n', sx)));
        assertTrue(s.startsWith("xref", xrefAt));
        String[] rows = s.substring(xrefAt, s.indexOf("trailer")).split("\n");
        int objects = Integer.parseInt(rows[1].split(" ")[1]);
        for (int k = 1; k < objects; k++) {
            int offset = Integer.parseInt(rows[1 + 1 + k].substring(0, 10));
            assertTrue(s.startsWith(k + " 0 obj", offset), "object " + k + " is not at offset " + offset);
        }
    }

    @Test void oneCertificatePerGoldPieceAndNoneForSouvenirs() {
        TestData.FakeStore store = new TestData.FakeStore();
        Sale sale = paidSale(store, store.service());
        DocumentService docs = new DocumentService(store.jewelry, store.rateRepo);
        String s = text(docs.certificates(sale).render());
        assertTrue(s.contains("CERTIFICATE OF AUTHENTICITY"));
        assertTrue(s.contains("EAA-18-1001"));                                      // hallmark number
        assertTrue(s.contains("Diamond"));
        assertEquals(1, s.split("/Type /Page /Parent", -1).length - 1);

        SaleService svc = store.service();
        Sale souvenirOnly = svc.startSale(TestData.cashier(), null, null);
        svc.addProductLine(souvenirOnly, "PP-SCRL-006", 1);
        assertThrows(ValidationException.class, () -> docs.certificates(souvenirOnly));
    }

    @Test void verificationCodeIsStableAndChangesWhenTheDataChanges() {
        com.semiramis.model.JewelryItem item = TestData.ring();
        Certificate base = new Certificate("INV-1", java.time.LocalDate.of(2026, 12, 5), "A B", item,
                new BigDecimal("6.160"), new BigDecimal("3900.00"));
        Certificate heavier = new Certificate("INV-1", java.time.LocalDate.of(2026, 12, 5), "A B", item,
                new BigDecimal("6.260"), new BigDecimal("3900.00"));
        assertEquals(CertificateDocument.verificationCode(base), CertificateDocument.verificationCode(base));
        assertNotEquals(CertificateDocument.verificationCode(base), CertificateDocument.verificationCode(heavier));
        assertTrue(CertificateDocument.verificationCode(base).matches("[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}"));
    }

    @Test void fontWidthsFollowTheAdobeMetrics() {
        assertEquals(22.78, PdfFont.REGULAR.width("Hello", 10), 0.001);              // 722+556+222+222+556 = 2278
        assertTrue(PdfFont.BOLD.width("Hello", 10) > PdfFont.REGULAR.width("Hello", 10));
        assertEquals("Hel...", PdfFont.REGULAR.fit("Hello world", 10, 25));
        assertEquals("Hi", PdfFont.REGULAR.fit("Hi", 10, 100));
    }

    @Test void specialCharactersAreEscapedAndUnsupportedOnesBecomeQuestionMarks() {
        PdfWriter w = new PdfWriter("t");
        w.newPage().text(10, 10, PdfFont.REGULAR, 10, PdfColor.INK, "a(b)c\\d مرحبا");
        String s = text(w.toBytes());
        assertTrue(s.contains("(a\\(b\\)c\\\\d ?????) Tj"));
    }

    @Test void aLongInvoiceContinuesOnASecondPage() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        for (int i = 0; i < 40; i++) svc.addProductLine(sale, "PP-SCRL-006", 1);
        svc.pay(sale, "Cash", "EGP", sale.balanceDue().getAmount());
        String s = text(new DocumentService(store.jewelry, store.rateRepo).receipt(sale).render());
        assertTrue(s.contains("/Count 2") || s.contains("/Count 3"));
        assertTrue(s.contains("RECEIPT \\(continued\\)"));      // parentheses are escaped inside a PDF string
    }
}
