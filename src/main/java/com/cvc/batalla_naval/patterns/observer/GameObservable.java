package com.cvc.batalla_naval.patterns.observer;

/**
 * Observable interface for game events.
 * Follows the Observer pattern.
 */
public interface GameObservable {
    void addObserver(GameObserver observer);
    void removeObserver(GameObserver observer);
    void notifyObservers(GameEvent event);
}