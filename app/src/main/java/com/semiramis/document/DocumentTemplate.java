package com.semiramis.document;

import com.semiramis.exception.DocumentException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * Abstract parent of every printable document. {@link #render()} fixes the order of work
 * (create the PDF, let the child class draw its pages, assemble the bytes); each child only
 * supplies {@link #title()} and {@link #build(PdfWriter)}.
 */
public abstract class DocumentTemplate {

    protected abstract String title();

    protected abstract void build(PdfWriter pdf);

    /** final: children cannot change the order of the steps. */
    public final byte[] render() {
        PdfWriter pdf = new PdfWriter(title());
        build(pdf);
        return pdf.toBytes();
    }

    /** Render and write the file into {@code dir} (created if missing). Returns the file written. */
    public final File saveTo(File dir, String fileName) {
        if (!dir.exists() && !dir.mkdirs())
            throw new DocumentException("Could not create the folder " + dir);
        File file = new File(dir, fileName.replaceAll("[^A-Za-z0-9._-]", "_"));
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(file);
            out.write(render());
            return file;
        } catch (IOException e) {
            throw new DocumentException("Could not save " + fileName + ": " + e.getMessage(), e);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                    // the file is already written or the error is already reported
                }
            }
        }
    }

    protected static String money(BigDecimal v) { return String.format(Locale.US, "%,.2f", v); }
}
