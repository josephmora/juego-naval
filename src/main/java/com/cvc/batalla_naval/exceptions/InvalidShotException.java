package com.cvc.batalla_naval.exceptions;

/**
 * Exception thrown when a shot is invalid.
 */
public class InvalidShotException extends GameException {
    public InvalidShotException(String message) {
        super(message);
    }
}