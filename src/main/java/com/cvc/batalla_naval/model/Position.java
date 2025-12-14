package com.cvc.batalla_naval.model;

import java.io.Serial;
import java.io.Serializable;

public class Position implements Serializable, Comparable<Position> {
    @Serial
    private static final long serialVersionUID = 1L;
    private final int x;
    private final int y;

    public Position(int x, int y) {
        if (x < 0 || x >= 10 || y < 0 || y >= 10) {
            throw new IllegalArgumentException("Posición fuera de los límites (0-9)" + x + "," + y);
        }
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public String toString() {
        char letra = (char) ('A' + y);
        return letra + "" + (x + 1);
    }

    @Override
    public int compareTo(Position other) {
        int xCompare = Integer.compare(this.x, other.x);
        return (xCompare != 0 )? xCompare : Integer.compare(this.y, other.y);
    }
}