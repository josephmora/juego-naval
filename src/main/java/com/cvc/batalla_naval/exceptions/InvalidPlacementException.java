package com.cvc.batalla_naval.exceptions;

/**
 * Exception thrown when a ship cannot be placed.
 */
public class InvalidPlacementException extends GameException {
    public InvalidPlacementException(String message) {
        super(message);
    }
}