package com.semiramis.document;

/** An RGB colour with components from 0 to 1. The common colours are ready-made constants. */
public class PdfColor {
    public static final PdfColor INK = new PdfColor(0.12, 0.12, 0.14);
    public static final PdfColor GREY = new PdfColor(0.42, 0.42, 0.46);
    public static final PdfColor GOLD = new PdfColor(0.66, 0.48, 0.07);
    public static final PdfColor PALE = new PdfColor(0.97, 0.94, 0.85);
    public static final PdfColor WHITE = new PdfColor(1, 1, 1);
    public static final PdfColor RULE = new PdfColor(0.80, 0.80, 0.82);

    private final double r;
    private final double g;
    private final double b;

    public PdfColor(double r, double g, double b) {
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public double getR() { return r; }
    public double getG() { return g; }
    public double getB() { return b; }
}
