package com.semiramis.model;

/** A currency the bazaar accepts (CURRENCIES table). */
public class Currency {
    private final String code;
    private final String name;

    public Currency(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    @Override public String toString() { return code + " - " + name; }
}
