package com.semiramis.tui;

import com.semiramis.repo.ReportTable;
import java.util.ArrayList;

/** Draws rows as an aligned text table. Columns are as wide as their longest cell, up to a limit. */
final class TextTable {
    private static final int MAX_WIDTH = 34;

    private final String[] headers;
    private final ArrayList<String[]> rows = new ArrayList<>();
    private boolean numbered;

    TextTable(String[] headers) { this.headers = headers; }

    /** A table filled from a database report. */
    static TextTable from(ReportTable t) {
        String[] h = new String[t.getHeaders().size()];
        for (int i = 0; i < h.length; i++) h[i] = t.getHeaders().get(i);
        TextTable tt = new TextTable(h);
        for (String[] r : t.getRows()) tt.addRow(r);
        return tt;
    }

    /** Adds a leading "#" column (1, 2, 3 ...) so the user can pick a row by number. */
    TextTable numbered() {
        numbered = true;
        return this;
    }

    TextTable addRow(String[] cells) {
        rows.add(cells);
        return this;
    }

    void print(Console console) {
        if (rows.isEmpty()) {
            console.println(console.dim("  (no rows)"));
            return;
        }
        int extra = numbered ? 1 : 0;
        String[] h = new String[headers.length + extra];
        if (numbered) h[0] = "#";
        for (int c = 0; c < headers.length; c++) h[c + extra] = headers[c];

        // array of arrays: one String[] per row
        String[][] body = new String[rows.size()][h.length];
        for (int i = 0; i < rows.size(); i++) {
            if (numbered) body[i][0] = String.valueOf(i + 1);
            String[] r = rows.get(i);
            for (int c = 0; c < headers.length; c++) {
                body[i][c + extra] = (c < r.length && r[c] != null) ? r[c] : "";
            }
        }

        int[] w = new int[h.length];
        for (int c = 0; c < h.length; c++) w[c] = h[c].length();
        for (String[] r : body) {
            for (int c = 0; c < w.length; c++) w[c] = Math.max(w[c], r[c].length());
        }
        for (int c = 0; c < w.length; c++) w[c] = Math.min(w[c], MAX_WIDTH);

        console.println(console.bold(line(h, w)));
        StringBuilder rule = new StringBuilder("  ");
        for (int c = 0; c < w.length; c++) {
            rule.append("-".repeat(w[c]));
            if (c < w.length - 1) rule.append("-+-");
        }
        console.println(rule.toString());
        for (String[] r : body) console.println(line(r, w));
        console.println(console.dim("  " + rows.size() + " row(s)"));
    }

    private static String line(String[] cells, int[] w) {
        StringBuilder sb = new StringBuilder("  ");
        for (int c = 0; c < w.length; c++) {
            String v = cells[c];
            if (v.length() > w[c]) v = v.substring(0, w[c] - 1) + "~";
            sb.append(String.format("%-" + w[c] + "s", v));
            if (c < w.length - 1) sb.append(" | ");
        }
        return sb.toString();
    }
}
