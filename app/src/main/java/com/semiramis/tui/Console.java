package com.semiramis.tui;

import com.semiramis.exception.SemiramisException;
import com.semiramis.exception.ValidationException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Every keyboard read and screen write of the text UI goes through here, so the screens only
 * describe WHAT to ask; this class knows HOW to ask it, re-asks on bad input, and turns rule
 * violations into a friendly message instead of a crash.
 */
final class Console {
    private static final String RESET = "\u001B[0m";

    private final BufferedReader in;
    private final PrintStream out;
    private final boolean color;

    Console() {
        this.in = new BufferedReader(new InputStreamReader(System.in));
        this.out = System.out;
        // Windows Terminal and Unix terminals understand ANSI colours; the old console window does not.
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        this.color = System.getenv("NO_COLOR") == null && (!windows || System.getenv("WT_SESSION") != null);
    }

    // ----------------------------------------------------------------- output

    void println() { out.println(); }
    void println(String s) { out.println(s); }

    void heading(String title) {
        out.println();
        out.println(bold("== " + title + " " + "=".repeat(Math.max(3, 60 - title.length()))));
    }

    void ok(String msg)    { out.println(green("OK  ") + msg); }
    void warn(String msg)  { out.println(yellow("!   ") + msg); }
    void error(String msg) { out.println(red("!!  ") + msg); }

    String bold(String s)   { return paint("\u001B[1m", s); }
    String green(String s)  { return paint("\u001B[32m", s); }
    String red(String s)    { return paint("\u001B[31m", s); }
    String yellow(String s) { return paint("\u001B[33m", s); }
    String dim(String s)    { return paint("\u001B[2m", s); }

    private String paint(String code, String s) { return color ? code + s + RESET : s; }

    // ----------------------------------------------------------------- input

    /** One line from the keyboard, trimmed. */
    String ask(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        String line;
        try {
            line = in.readLine();
        } catch (IOException e) {
            throw new InputClosedException();
        }
        if (line == null) throw new InputClosedException();
        return line.trim();
    }

    String askRequired(String prompt) {
        while (true) {
            String s = ask(prompt);
            if (!s.isEmpty()) return s;
            warn("A value is required.");
        }
    }

    /** Empty answer means "none". */
    String askOptional(String prompt) {
        String s = ask(prompt + " (Enter to skip)");
        return s.isEmpty() ? null : s;
    }

    /** A whole number between min and max. {@code dflt} (a wrapper, so it can be null) is used for an empty answer. */
    int askInt(String prompt, int min, int max, Integer dflt) {
        while (true) {
            String s = ask(prompt + (dflt == null ? "" : " [" + dflt + "]"));
            if (s.isEmpty() && dflt != null) return dflt;          // unboxing
            try {
                int v = Integer.parseInt(s);                       // wrapper class method: text -> int
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
                // fall through to the message
            }
            warn("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    /** Overloaded: no default value. */
    int askInt(String prompt, int min, int max) { return askInt(prompt, min, max, null); }

    BigDecimal askDecimal(String prompt) {
        while (true) {
            String s = ask(prompt);
            try {
                return new BigDecimal(s);
            } catch (NumberFormatException e) {
                warn("Please enter a valid number, for example 1250.50");
            }
        }
    }

    LocalDate askDate(String prompt, LocalDate dflt) {
        while (true) {
            String s = ask(prompt + " (yyyy-mm-dd) [" + dflt + "]");
            if (s.isEmpty()) return dflt;
            try {
                return LocalDate.parse(s);
            } catch (DateTimeParseException e) {
                warn("Use the format yyyy-mm-dd, for example " + dflt);
            }
        }
    }

    boolean confirm(String prompt) {
        String s = ask(prompt + " (y/n)");
        return s.equalsIgnoreCase("y") || s.equalsIgnoreCase("yes");
    }

    void pause() { ask(dim("Press Enter to continue")); }

    /** A numbered menu. Returns the chosen option (1..n), or 0 for the last line ("Back" / "Exit"). */
    int menu(String title, String[] options, String zeroLabel) {
        out.println();
        out.println(bold(title));
        for (int i = 0; i < options.length; i++) {
            out.printf("  %2d) %s%n", i + 1, options[i]);
        }
        out.printf("  %2d) %s%n", 0, zeroLabel);
        return askInt("Choose", 0, options.length);
    }

    /**
     * Generic method: pick one item of any type T from a numbered list (each item is shown with its toString()).
     * 0 means "none" when {@code noneLabel} is given, otherwise it cancels the action.
     */
    <T> T choose(String title, ArrayList<T> items, String noneLabel) {
        if (items.isEmpty()) {
            if (noneLabel != null) return null;               // optional choice with nothing to pick: "none"
            throw new ValidationException("There is nothing to choose from for: " + title);
        }
        out.println(bold(title));
        for (int i = 0; i < items.size(); i++) {
            out.printf("  %2d) %s%n", i + 1, items.get(i));
        }
        out.printf("  %2d) %s%n", 0, noneLabel == null ? "Cancel" : noneLabel);
        int n = askInt("Number", 0, items.size());
        if (n == 0) {
            if (noneLabel == null) throw new CancelledException();
            return null;
        }
        return items.get(n - 1);
    }

    /** Pick one text from an array, e.g. one of Customer.TYPES. */
    String choose(String title, String[] texts) {
        ArrayList<String> list = new ArrayList<>();
        for (String t : texts) list.add(t);
        return choose(title, list, null);
    }

    /** Generic method: pick several items, typed as numbers separated by commas, e.g. 1,3,4 */
    <T> ArrayList<T> chooseMany(String title, ArrayList<T> items) {
        if (items.isEmpty()) throw new ValidationException("There is nothing to choose from for: " + title);
        out.println(bold(title));
        for (int i = 0; i < items.size(); i++) {
            out.printf("  %2d) %s%n", i + 1, items.get(i));
        }
        while (true) {
            String s = ask("Numbers separated by commas (e.g. 1,3)");
            ArrayList<T> result = new ArrayList<>();
            boolean valid = !s.isEmpty();
            String[] parts = s.split(",");
            for (int i = 0; i < parts.length && valid; i++) {
                try {
                    int n = Integer.parseInt(parts[i].trim());
                    if (n < 1 || n > items.size()) valid = false;
                    else if (!result.contains(items.get(n - 1))) result.add(items.get(n - 1));
                } catch (NumberFormatException e) {
                    valid = false;
                }
            }
            if (valid) return result;
            warn("Enter numbers from 1 to " + items.size() + ", separated by commas.");
        }
    }

    // ----------------------------------------------------------------- error handling

    /** Turns an exception from an action into a message. The order of the checks matters: most specific first. */
    void report(RuntimeException e) {
        if (e instanceof CancelledException) {
            println(dim("Cancelled."));
        } else if (e instanceof SemiramisException) {
            warn(e.getMessage());                 // a business rule said no (our own exceptions)
        } else if (e instanceof NumberFormatException) {
            warn("Please enter a valid number.");
        } else {
            error("Unexpected error: " + e);
        }
    }
}
