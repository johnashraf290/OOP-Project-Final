package com.semiramis.exception;

/** A jewelry item cannot be sold (missing or not in showcase). */
public class ItemNotAvailableException extends SemiramisException {
    public ItemNotAvailableException(String message) { super(message); }
    public ItemNotAvailableException(String message, Throwable cause) { super(message, cause); }
}
