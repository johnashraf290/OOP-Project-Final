package com.semiramis.document;

import java.util.Locale;

/**
 * One page of a PDF. Coordinates are in points, origin at the bottom-left corner.
 * Every drawing method returns {@code this}, so calls can be chained.
 */
public class PdfPage {
    private final double width;
    private final double height;
    private final StringBuilder ops = new StringBuilder();     // the drawing commands of the page

    PdfPage(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public double getWidth() { return width; }
    public double getHeight() { return height; }
    String getOps() { return ops.toString(); }

    public PdfPage text(double x, double y, PdfFont font, double size, PdfColor color, String s) {
        ops.append(fill(color)).append("BT /").append(font.getResource()).append(' ').append(n(size)).append(" Tf 1 0 0 1 ")
           .append(n(x)).append(' ').append(n(y)).append(" Tm (").append(PdfWriter.escape(s)).append(") Tj ET\n");
        return this;
    }

    public PdfPage textRight(double xRight, double y, PdfFont font, double size, PdfColor color, String s) {
        return text(xRight - font.width(s, size), y, font, size, color, s);
    }

    public PdfPage textCentered(double xCenter, double y, PdfFont font, double size, PdfColor color, String s) {
        return text(xCenter - font.width(s, size) / 2, y, font, size, color, s);
    }

    public PdfPage line(double x1, double y1, double x2, double y2, double lineWidth, PdfColor color) {
        ops.append(stroke(color)).append(n(lineWidth)).append(" w ").append(n(x1)).append(' ').append(n(y1))
           .append(" m ").append(n(x2)).append(' ').append(n(y2)).append(" l S\n");
        return this;
    }

    public PdfPage rect(double x, double y, double w, double h, double lineWidth, PdfColor color) {
        ops.append(stroke(color)).append(n(lineWidth)).append(" w ").append(n(x)).append(' ').append(n(y))
           .append(' ').append(n(w)).append(' ').append(n(h)).append(" re S\n");
        return this;
    }

    public PdfPage fillRect(double x, double y, double w, double h, PdfColor color) {
        ops.append(fill(color)).append(n(x)).append(' ').append(n(y)).append(' ').append(n(w)).append(' ')
           .append(n(h)).append(" re f\n");
        return this;
    }

    private static String fill(PdfColor c) { return n(c.getR()) + " " + n(c.getG()) + " " + n(c.getB()) + " rg\n"; }
    private static String stroke(PdfColor c) { return n(c.getR()) + " " + n(c.getG()) + " " + n(c.getB()) + " RG\n"; }

    static String n(double v) { return String.format(Locale.US, "%.2f", v); }
}
