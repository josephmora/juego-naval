package com.cvc.batalla_naval.patterns.observer;

/**
 * Observer interface for the game events.
 * Follows the Observer pattern.
 */
public interface GameObserver {
    void update(GameEvent event);
}