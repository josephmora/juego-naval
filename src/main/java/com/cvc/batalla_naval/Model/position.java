package com.cvc.batalla_naval.Model;

import java.io.Serializable;

/**
 * Represents a position on the game board with row and column coordinates.
 * Implements Serializable for game state persistence.
 */
public class Position implements Serializable, Comparable<Position> {
    private static final long serialVersionUID = 1L;

    private final int row;
    private final int column;

    public Position(int row, int column) {
        if (row < 0 || row >= 10 || column < 0 || column >= 10) {
            throw new IllegalArgumentException("Position coordinates must be between 0 and 9");
        }
        this.row = row;
        this.column = column;
    }

    public int getRow() { return row; }
    public int getColumn() { return column; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return row == position.row && column == position.column;
    }

    @Override
    public int hashCode() {
        return 31 * row + column;
    }

    @Override
    public String toString() {
        return "(" + (row + 1) + ", " + (char)('A' + column) + ")";
    }

    @Override
    public int compareTo(Position other) {
        int rowCompare = Integer.compare(this.row, other.row);
        return (rowCompare != 0) ? rowCompare : Integer.compare(this.column, other.column);
    }
}