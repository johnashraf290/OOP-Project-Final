package com.semiramis.document;


import com.semiramis.model.ItemStone;
import com.semiramis.model.JewelryItem;
import com.semiramis.model.Metal;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

/** A certificate of authenticity, one landscape page per gold or silver piece on the invoice. */
public class CertificateDocument extends DocumentTemplate {


    private static final double W = 842;      // landscape A4
    private static final double H = 595;

    private final ArrayList<Certificate> certificates;

    public CertificateDocument(ArrayList<Certificate> certificates) {
        this.certificates = new ArrayList<>(certificates);
    }

    @Override protected String title() {
        return "Certificates of authenticity " + (certificates.isEmpty() ? "" : certificates.get(0).getInvoiceNo());
    }

    @Override protected void build(PdfWriter pdf) {
        for (Certificate c : certificates) page(pdf.newPage(W, H), c);
    }

    /**
     * A short fingerprint of the data printed on the certificate (first 48 bits of a SHA-256 hash).
     * The shop can recompute it from its records; a changed weight, tag or invoice gives a different code.
     * It is a checksum, not a digital signature.
     */
    public static String verificationCode(Certificate c) {
        String data = String.join("|", c.getItem().getTagNo(), String.valueOf(c.getItem().getHallmarkNo()), c.getInvoiceNo(),
                c.getNetWeightG().setScale(3, RoundingMode.HALF_UP).toPlainString(),
                c.getRatePerGram().setScale(2, RoundingMode.HALF_UP).toPlainString());
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 6; i++) hex.append(String.format("%02X", hash[i]));
            return hex.substring(0, 4) + "-" + hex.substring(4, 8) + "-" + hex.substring(8, 12);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is part of every Java runtime", e);
        }
    }

    private void page(PdfPage p, Certificate c) {
        JewelryItem item = c.getItem();
        Metal metal = item.getMetal();

        p.rect(24, 24, W - 48, H - 48, 2.2, PdfColor.GOLD);
        p.rect(32, 32, W - 64, H - 64, 0.6, PdfColor.GOLD);
        p.textCentered(W / 2, 528, PdfFont.BOLD, 11, PdfColor.GREY, "SEMIRAMIS 1 BAZAAR  -  LUXOR, EGYPT");
        p.textCentered(W / 2, 486, PdfFont.SERIF_BOLD, 30, PdfColor.GOLD, "CERTIFICATE OF AUTHENTICITY");
        p.line(300, 472, W - 300, 472, 0.8, PdfColor.GOLD);
        p.textCentered(W / 2, 450, PdfFont.REGULAR, 11, PdfColor.INK,
                "This certifies that the piece described below was sold by Semiramis 1 Bazaar");
        p.textCentered(W / 2, 435, PdfFont.REGULAR, 11, PdfColor.INK,
                "and that its metal and weights are as recorded in our hallmark register.");

        double leftX = 80, rightX = 450, y = 395;
        detail(p, leftX, y, "PIECE", item.getProduct().getName());
        detail(p, leftX, y - 40, "TAG NUMBER", item.getTagNo());
        detail(p, leftX, y - 80, "HALLMARK NUMBER", String.valueOf(item.getHallmarkNo()));
        detail(p, leftX, y - 120, "METAL", metal.getName() + " " + metal.getPurityGrade()
                + "  (" + metal.getFineness() + "/1000)");
        detail(p, leftX, y - 160, "GROSS WEIGHT", item.getGrossWeight().setScale(3, RoundingMode.HALF_UP).toPlainString() + " g");

        detail(p, rightX, y, "NET METAL WEIGHT", c.getNetWeightG().setScale(3, RoundingMode.HALF_UP).toPlainString() + " g");
        detail(p, rightX, y - 40, "GRAM RATE ON THE DAY OF SALE", String.format(Locale.US, "%,.2f EGP per gram", c.getRatePerGram()));
        detail(p, rightX, y - 80, "SOLD ON", c.getSoldOn().toString() + "   (invoice " + c.getInvoiceNo() + ")");
        detail(p, rightX, y - 120, "ISSUED TO", c.getIssuedTo() == null ? "Walk-in customer" : c.getIssuedTo());
        detail(p, rightX, y - 160, "STONES", stonesSummary(item));

        String code = verificationCode(c);
        p.rect(W / 2 - 110, 118, 220, 44, 0.8, PdfColor.GOLD);
        p.textCentered(W / 2, 150, PdfFont.REGULAR, 8, PdfColor.GREY, "VERIFICATION CODE");
        p.textCentered(W / 2, 129, PdfFont.BOLD, 16, PdfColor.INK, code);
        p.textCentered(W / 2, 104, PdfFont.REGULAR, 7.5, PdfColor.GREY,
                "Computed from the tag, hallmark, invoice, net weight and rate printed above.");

        p.line(80, 70, 280, 70, 0.6, PdfColor.INK);
        p.text(80, 58, PdfFont.REGULAR, 8.5, PdfColor.GREY, "Authorised signature");
        p.line(W - 280, 70, W - 80, 70, 0.6, PdfColor.INK);
        p.textRight(W - 80, 58, PdfFont.REGULAR, 8.5, PdfColor.GREY, "Goldsmith / stamp");
    }

    private static void detail(PdfPage p, double x, double y, String label, String value) {
        p.text(x, y, PdfFont.REGULAR, 8, PdfColor.GREY, label);
        p.text(x, y - 15, PdfFont.BOLD, 12.5, PdfColor.INK, PdfFont.BOLD.fit(value, 12.5, 330));
    }

    private static String stonesSummary(JewelryItem item) {
        ArrayList<ItemStone> stones = item.getStones();
        if (stones.isEmpty()) return "None";
        BigDecimal carats = BigDecimal.ZERO;
        BigDecimal grams = BigDecimal.ZERO;
        ArrayList<String> names = new ArrayList<>();
        for (ItemStone s : stones) {
            carats = carats.add(s.getCaratWeight());
            grams = grams.add(s.grams());
            if (!names.contains(s.getName())) names.add(s.getName());     // each name once
        }
        return stones.size() + " x " + String.join(", ", names) + ", "
                + carats.setScale(3, RoundingMode.HALF_UP).toPlainString() + " ct ("
                + grams.setScale(3, RoundingMode.HALF_UP).toPlainString() + " g)";
    }
}
