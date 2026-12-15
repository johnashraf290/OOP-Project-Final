package com.semiramis.exception;

/** Input or object state violates a validation rule. */
public class ValidationException extends SemiramisException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
