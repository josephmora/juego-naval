package com.cvc.batalla_naval.Model;

/**
 * Represents different types of ships with their sizes.
 */
public enum ShipType {
    AIRCRAFT_CARRIER(4, "Portaaviones"),
    SUBMARINE(3, "Submarino"),
    DESTROYER(2, "Destructor"),
    FRIGATE(1, "Fragata");

    private final int size;
    private final String displayName;

    ShipType(int size, String displayName) {
        this.size = size;
        this.displayName = displayName;
    }

    public int getSize() { return size; }
    public String getDisplayName() { return displayName; }

    /**
     * Gets the quantity of each ship type for a player.
     */
    public int getQuantity() {
        return switch (this) {
            case AIRCRAFT_CARRIER -> 1;
            case SUBMARINE -> 2;
            case DESTROYER -> 3;
            case FRIGATE -> 4;
        };
    }
}