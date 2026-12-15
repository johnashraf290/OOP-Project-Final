package com.semiramis.exception;

/** The database could not be read or written. */
public class DataAccessException extends SemiramisException {
    public DataAccessException(String message) { super(message); }
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
