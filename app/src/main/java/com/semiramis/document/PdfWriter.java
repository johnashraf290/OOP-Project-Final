package com.semiramis.document;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

/**
 * A tiny PDF 1.4 writer: pages made of text, lines and rectangles, using the three standard fonts.
 * It exists so the project needs no PDF library. Text is stored in WinAnsi (Western European);
 * characters outside it, such as Arabic letters, are printed as '?'.
 */
public final class PdfWriter {
    public static final double A4_WIDTH = 595;
    public static final double A4_HEIGHT = 842;
    private static final Charset WIN_ANSI = Charset.forName("windows-1252");

    private final String title;
    private final ArrayList<PdfPage> pages = new ArrayList<>();

    public PdfWriter(String title) { this.title = title; }

    /** Overloaded: an A4 page, or a page of any size. */
    public PdfPage newPage() { return newPage(A4_WIDTH, A4_HEIGHT); }

    public PdfPage newPage(double width, double height) {
        PdfPage p = new PdfPage(width, height);
        pages.add(p);
        return p;
    }

    /** Assemble the whole file: header, objects, cross-reference table and trailer. */
    public byte[] toBytes() {
        if (pages.isEmpty()) throw new IllegalStateException("A PDF needs at least one page");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ArrayList<Integer> offsets = new ArrayList<>();            // offsets.get(k) is where object k+1 starts
        write(out, "%PDF-1.4\n%âãÏÓ\n");

        // object numbers: 1 catalog, 2 page tree, 3-5 fonts, 6 info, then (page, content) pairs
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages.size(); i++) kids.append(7 + 2 * i).append(" 0 R ");
        object(out, offsets, "<< /Type /Catalog /Pages 2 0 R >>");
        object(out, offsets, "<< /Type /Pages /Kids [ " + kids + "] /Count " + pages.size() + " >>");
        for (PdfFont f : PdfFont.ALL) {
            object(out, offsets, "<< /Type /Font /Subtype /Type1 /BaseFont /" + f.getBaseFont() + " /Encoding /WinAnsiEncoding >>");
        }
        object(out, offsets, "<< /Title (" + escape(title) + ") /Producer (Semiramis 1 POS) >>");

        String fonts = "/Font << /F1 3 0 R /F2 4 0 R /F3 5 0 R >>";
        for (int i = 0; i < pages.size(); i++) {
            PdfPage p = pages.get(i);
            object(out, offsets, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PdfPage.n(p.getWidth()) + " "
                    + PdfPage.n(p.getHeight()) + "] /Resources << " + fonts + " >> /Contents " + (8 + 2 * i) + " 0 R >>");
            String content = p.getOps();
            object(out, offsets, "<< /Length " + content.length() + " >>\nstream\n" + content + "endstream");
        }

        int xref = out.size();
        int count = offsets.size() + 1;
        StringBuilder x = new StringBuilder("xref\n0 " + count + "\n0000000000 65535 f \n");
        for (int off : offsets) {                                   // unboxing: Integer -> int
            x.append(String.format(Locale.US, "%010d 00000 n \n", off));
        }
        x.append("trailer\n<< /Size ").append(count).append(" /Root 1 0 R /Info 6 0 R >>\nstartxref\n")
         .append(xref).append("\n%%EOF\n");
        write(out, x.toString());
        return out.toByteArray();
    }

    // ---- helpers ---------------------------------------------------------------------------------

    private static void object(ByteArrayOutputStream out, ArrayList<Integer> offsets, String body) {
        offsets.add(out.size());
        write(out, offsets.size() + " 0 obj\n" + body + "\nendobj\n");
    }

    /** Every character of the stream is one byte (ISO-8859-1), so /Length equals the string length. */
    private static void write(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(StandardCharsets.ISO_8859_1);
        out.write(b, 0, b.length);
    }

    /** Text -> WinAnsi bytes -> one char per byte, with (, ) and \ escaped. */
    static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (byte b : s.getBytes(WIN_ANSI)) {
            char c = (char) (b & 0xFF);
            if (c == '(' || c == ')' || c == '\\') sb.append('\\');
            sb.append(c);
        }
        return sb.toString();
    }
}
