package com.cvc.batalla_naval.patterns.observer;

import com.cvc.batalla_naval.Model.Position;

/**
 * Represents a game event for the Observer pattern.
 */
public class GameEvent {
    public enum EventType {
        SHIP_PLACED,
        SHOT_FIRED,
        SHIP_HIT,
        SHIP_SUNK,
        TURN_CHANGED,
        PHASE_CHANGED,
        GAME_OVER,
        GAME_LOADED,
        ERROR_OCCURRED
    }

    private final EventType type;
    private final Position position;
    private final Object data;

    public GameEvent(EventType type, Position position) {
        this(type, position, null);
    }

    public GameEvent(EventType type, Position position, Object data) {
        this.type = type;
        this.position = position;
        this.data = data;
    }

    // Getters
    public EventType getType() { return type; }
    public Position getPosition() { return position; }
    public Object getData() { return data; }
}