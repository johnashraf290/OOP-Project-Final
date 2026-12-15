package com.semiramis.tui;

import com.semiramis.service.Total;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Locale;

/** Charts drawn with plain characters: horizontal bars and a one-line sparkline. Only static methods. */
final class TextChart {
    private static final String LEVELS = "_.-~=+*#";

    private TextChart() { }

    /** Generic method: one bar per total, scaled so the biggest value fills {@code width} characters. */
    static <K> void bars(Console console, ArrayList<Total<K>> data, int width) {
        if (data.isEmpty()) {
            console.println(console.dim("  (no data)"));
            return;
        }
        double max = 0;
        int labelWidth = 4;
        for (Total<K> t : data) {
            max = Math.max(max, t.getAmount().doubleValue());
            labelWidth = Math.max(labelWidth, t.getKey().toString().length());
        }
        labelWidth = Math.min(24, labelWidth);
        for (Total<K> t : data) {
            int len = max == 0 ? 0 : (int) Math.round(t.getAmount().doubleValue() / max * width);
            String label = t.getKey().toString();
            if (label.length() > labelWidth) label = label.substring(0, labelWidth - 1) + "~";
            console.println(String.format(Locale.US, "  %-" + labelWidth + "s |%s %s",
                    label, console.green("#".repeat(Math.max(len, 0))), egp(t.getAmount())));
        }
    }

    /** A compact line chart: each reading becomes one character from low "_" to high "#". */
    static String sparkline(ArrayList<BigDecimal> values) {
        if (values.isEmpty()) return "";
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (BigDecimal v : values) {
            min = Math.min(min, v.doubleValue());
            max = Math.max(max, v.doubleValue());
        }
        StringBuilder sb = new StringBuilder();
        for (BigDecimal v : values) {
            int level;
            if (max == min) level = LEVELS.length() / 2;
            else level = (int) Math.round((v.doubleValue() - min) / (max - min) * (LEVELS.length() - 1));
            sb.append(LEVELS.charAt(level));
        }
        return sb.toString();
    }

    static String egp(BigDecimal v) { return String.format(Locale.US, "%,.0f EGP", v); }
}
