package com.semiramis.document;

import java.util.Locale;

/**
 * The three standard PDF fonts used by the documents (no font files needed: every PDF viewer has them).
 * Widths are the official Adobe AFM widths per 1000 em for the characters 32..126; they are used to
 * right-align and centre text.
 */
public final class PdfFont {
    public static final PdfFont REGULAR = new PdfFont("F1", "Helvetica", new int[]{
            278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278, 556, 556, 556,
            556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556, 1015, 667, 667, 722, 722, 667,
            611, 778, 722, 278, 500, 667, 556, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667, 944, 667,
            667, 611, 278, 278, 278, 469, 556, 333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500,
            222, 833, 556, 556, 556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584});
    public static final PdfFont BOLD = new PdfFont("F2", "Helvetica-Bold", new int[]{
            278, 333, 474, 556, 556, 889, 722, 238, 333, 333, 389, 584, 278, 333, 278, 278, 556, 556, 556,
            556, 556, 556, 556, 556, 556, 556, 333, 333, 584, 584, 584, 611, 975, 722, 722, 722, 722, 667,
            611, 778, 722, 278, 556, 722, 611, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667, 944, 667,
            667, 611, 333, 278, 333, 584, 556, 333, 556, 611, 556, 611, 556, 333, 611, 611, 278, 278, 556,
            278, 889, 611, 611, 611, 611, 389, 556, 333, 611, 556, 778, 556, 556, 500, 389, 280, 389, 584});
    public static final PdfFont SERIF_BOLD = new PdfFont("F3", "Times-Bold", new int[]{
            250, 333, 555, 500, 500, 1000, 833, 278, 333, 333, 500, 570, 250, 333, 250, 278, 500, 500, 500,
            500, 500, 500, 500, 500, 500, 500, 333, 333, 570, 570, 570, 500, 930, 722, 667, 722, 722, 667,
            611, 778, 778, 389, 500, 778, 667, 944, 722, 778, 611, 778, 722, 556, 667, 722, 722, 1000, 722,
            722, 667, 333, 278, 333, 581, 500, 333, 500, 556, 444, 556, 444, 333, 500, 556, 278, 333, 556,
            278, 833, 556, 500, 556, 556, 444, 389, 333, 556, 500, 722, 500, 500, 444, 394, 220, 394, 520});

    /** All fonts, in the order of their resource names F1, F2, F3. */
    public static final PdfFont[] ALL = { REGULAR, BOLD, SERIF_BOLD };

    private static final int FALLBACK_WIDTH = 556;       // accented letters are close to an average letter

    private final String resource;
    private final String baseFont;
    private final int[] widths;

    // private constructor: the only fonts that can exist are the three constants above
    private PdfFont(String resource, String baseFont, int[] widths) {
        this.resource = resource;
        this.baseFont = baseFont;
        this.widths = widths;
    }

    public String getResource() { return resource; }
    public String getBaseFont() { return baseFont; }

    /** Width in points of {@code text} set at {@code size} points. */
    public double width(String text, double size) {
        int total = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            total += (c >= 32 && c <= 126) ? widths[c - 32] : FALLBACK_WIDTH;
        }
        return total * size / 1000.0;
    }

    /** Shorten {@code text} with "..." until it fits in {@code maxWidth} points. */
    public String fit(String text, double size, double maxWidth) {
        if (width(text, size) <= maxWidth) return text;
        String s = text;
        while (s.length() > 1 && width(s + "...", size) > maxWidth) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    @Override public String toString() { return baseFont.toLowerCase(Locale.ROOT); }
}
