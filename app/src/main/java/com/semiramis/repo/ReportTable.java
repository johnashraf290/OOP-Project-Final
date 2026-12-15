package com.semiramis.repo;

import java.util.ArrayList;

/** Result of a read-only report: column headers plus rows of text, ready to print as a table. */
public class ReportTable {
    private final ArrayList<String> headers;
    private final ArrayList<String[]> rows;

    public ReportTable(ArrayList<String> headers, ArrayList<String[]> rows) {
        this.headers = headers;
        this.rows = rows;
    }

    public ArrayList<String> getHeaders() { return headers; }
    public ArrayList<String[]> getRows() { return rows; }
}
