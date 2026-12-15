package com.semiramis.exception;

/** Base type for every error raised by the application's own rules. */
public class SemiramisException extends RuntimeException {
    public SemiramisException(String message) { super(message); }
    public SemiramisException(String message, Throwable cause) { super(message, cause); }
}
