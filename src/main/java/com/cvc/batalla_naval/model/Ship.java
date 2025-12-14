package com.cvc.batalla_naval.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ship implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        PORTAAVIONES(4, "Portaaviones"),
        SUBMARINO(3, "Submarino"),
        DESTRUCTOR(2, "Destructor"),
        FRAGATA(1, "Fragata");

        private final int size;
        private final String name;

        Type(int size, String name) {
            this.size = size;
            this.name = name;
        }

        public int getSize() { return size; }
        public String getName() { return name; }
    }

    public enum Orientation {
        HORIZONTAL,
        VERTICAL
    }

    private final Type type;
    private final Position start;
    private final Orientation orientation;
    private final List<Boolean> hits;
    private boolean sunk;

    public Ship(Type type, Position start, Orientation orientation) {
        this.type = type;
        this.start = start;
        this.orientation = orientation;
        this.hits = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            hits.add(false);
        }
        this.sunk = false;
    }

    public boolean occupiesPosition(Position pos) {
        if (orientation == Orientation.HORIZONTAL) {
            return pos.getY() == start.getY() &&
                    pos.getX() >= start.getX() &&
                    pos.getX() < start.getX() + type.getSize();
        } else {
            return pos.getX() == start.getX() &&
                    pos.getY() >= start.getY() &&
                    pos.getY() < start.getY() + type.getSize();
        }
    }

    public boolean hit(Position pos) {
        int segment = getSegment(pos);
        if (segment >= 0 && !hits.get(segment)) {
            hits.set(segment, true);
            sunk = hits.stream().allMatch(h -> h);
            return true;
        }
        return false;
    }

    private int getSegment(Position pos) {
        if (orientation == Orientation.HORIZONTAL) {
            return pos.getX() - start.getX();
        } else {
            return pos.getY() - start.getY();
        }
    }

    public boolean isSunk() { return sunk; }
    public Type getType() { return type; }
    public Position getStart() { return start; }
    public Orientation getOrientation() { return orientation; }
    public List<Position> getAllPositions() {
        List<Position> positions = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(new Position(start.getX() + i, start.getY()));
            } else {
                positions.add(new Position(start.getX(), start.getY() + i));
            }
        }
        return positions;
    }
}