package com.semiramis.exception;

/** A custom order cannot move to the requested state. */
public class InvalidStateTransitionException extends SemiramisException {
    public InvalidStateTransitionException(String message) { super(message); }
    public InvalidStateTransitionException(String message, Throwable cause) { super(message, cause); }
}
