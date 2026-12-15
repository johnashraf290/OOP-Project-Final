package com.semiramis.exception;

/** A payment breaks a payment-method or settlement rule. */
public class InvalidPaymentException extends SemiramisException {
    public InvalidPaymentException(String message) { super(message); }
    public InvalidPaymentException(String message, Throwable cause) { super(message, cause); }
}
