package com.cvc.batalla_naval.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ship implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public enum Type {
        PORTAAVIONES(4, "portavion"),
        SUBMARINO(3, "submarino"),
        DESTRUCTOR(2, "destructor"),
        FRAGATA(1, "fragata");

        private final int size;
        private final String imageName;

        Type(int size, String imageName) {
            this.size = size;
            this.imageName = imageName;
        }

        public int getSize() {
            return size;
        }

        public String getImageName() {
            return imageName;
        }
    }

    public enum Orientation {
        HORIZONTAL,
        VERTICAL
    }

    public enum Direction {
        LEFT_TO_RIGHT, // I_D
        RIGHT_TO_LEFT, // D_I
        TOP_TO_BOTTOM, // I_D (vertical)
        BOTTOM_TO_TOP // D_I (vertical)
    }

    private final Type type;
    private final Position start;
    private final Orientation orientation;
    private final Direction direction;
    private final List<Boolean> hits;

    public Ship(Type type, Position start, Orientation orientation) {
        this.type = type;
        this.start = start;
        this.orientation = orientation;
        this.direction = Direction.LEFT_TO_RIGHT; // Por defecto
        this.hits = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            hits.add(false);
        }
    }

    public Ship(Type type, Position start, Orientation orientation, Direction direction) {
        this.type = type;
        this.start = start;
        this.orientation = orientation;
        this.direction = direction;
        this.hits = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            hits.add(false);
        }
    }

    public boolean isAt(Position pos) {
        List<Position> positions = getAllPositions();
        return positions.contains(pos);
    }

    public boolean hit(Position pos) {
        int index = getSegmentIndex(pos);
        if (index >= 0 && index < hits.size()) {
            hits.set(index, true);
            return true;
        }
        return false;
    }

    public boolean isSunk() {
        return hits.stream().allMatch(hit -> hit);
    }

    private int getSegmentIndex(Position pos) {
        List<Position> positions = getAllPositions();
        return positions.indexOf(pos);
    }

    public List<Position> getAllPositions() {
        List<Position> positions = new ArrayList<>();

        for (int i = 0; i < type.getSize(); i++) {
            int x = start.getX();
            int y = start.getY();

            if (orientation == Orientation.HORIZONTAL) {
                if (direction == Direction.LEFT_TO_RIGHT) {
                    x = start.getX() + i;
                } else { // RIGHT_TO_LEFT
                    x = start.getX() - i;
                }
            } else { // VERTICAL
                if (direction == Direction.TOP_TO_BOTTOM) {
                    y = start.getY() + i;
                } else { // BOTTOM_TO_TOP
                    y = start.getY() - i;
                }
            }

            positions.add(new Position(x, y));
        }

        return positions;
    }

    /**
     * Gets the image path for a specific segment of the ship
     * 
     * @param segmentIndex 0-based index of the segment
     * @return Path to the image for that segment
     */
    public String getImagePathForSegment(int segmentIndex) {
        if (segmentIndex < 0 || segmentIndex >= type.getSize()) {
            return null;
        }

        // Determine direction string based on orientation and direction
        String directionCode;
        if (orientation == Orientation.HORIZONTAL) {
            directionCode = (direction == Direction.LEFT_TO_RIGHT) ? "I_D" : "D_I";
        } else {
            directionCode = (direction == Direction.TOP_TO_BOTTOM) ? "S_I" : "I_S";
        }

        // Calculate which part number to use (considering direction)
        int partNumber = segmentIndex + 1;
        if ((orientation == Orientation.HORIZONTAL && direction == Direction.RIGHT_TO_LEFT) ||
                (orientation == Orientation.VERTICAL && direction == Direction.BOTTOM_TO_TOP)) {
            // Reverse the order of parts
            partNumber = type.getSize() - segmentIndex;
        }

        // Recurso real vive bajo /com/cvc/batalla_naval/images/
        return "/com/cvc/batalla_naval/images/" + type.getImageName() + "_" +
                (orientation == Orientation.HORIZONTAL ? "H" : "V") + "_" +
                directionCode + "/" + partNumber + ".png";
    }

    /**
     * Gets all image paths for this ship in order
     */
    public List<String> getAllImagePaths() {
        List<String> paths = new ArrayList<>();
        for (int i = 0; i < type.getSize(); i++) {
            paths.add(getImagePathForSegment(i));
        }
        return paths;
    }

    // Getters
    public Type getType() {
        return type;
    }

    public Position getStart() {
        return start;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean isHitAt(Position pos) {
        int index = getSegmentIndex(pos);
        return index >= 0 && index < hits.size() && hits.get(index);
    }
}