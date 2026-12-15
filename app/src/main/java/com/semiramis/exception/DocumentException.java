package com.semiramis.exception;

/** A receipt or certificate could not be produced or saved. */
public class DocumentException extends SemiramisException {
    public DocumentException(String message) { super(message); }
    public DocumentException(String message, Throwable cause) { super(message, cause); }
}
