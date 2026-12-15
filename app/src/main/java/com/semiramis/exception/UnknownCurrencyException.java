package com.semiramis.exception;

/** A currency has no exchange rate on file. */
public class UnknownCurrencyException extends SemiramisException {
    public UnknownCurrencyException(String message) { super(message); }
    public UnknownCurrencyException(String message, Throwable cause) { super(message, cause); }
}
