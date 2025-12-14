package com.cvc.batalla_naval.model;

import java.util.*;

public class Board {
    public static final int SIZE = 10;

    private final List<Ship> ships = new ArrayList<>();
    private final Set<Position> shots = new HashSet<>();
    private final Map<Position, Ship> positionToShip = new HashMap<>();

    public boolean placeShip(Ship ship) {
        // Check bounds
        for (Position pos : ship.getAllPositions()) {
            if (pos.getX() < 0 || pos.getX() >= SIZE ||
                    pos.getY() < 0 || pos.getY() >= SIZE) {
                return false;
            }
        }

        // Check overlap
        for (Position pos : ship.getAllPositions()) {
            if (positionToShip.containsKey(pos)) {
                return false;
            }
        }

        // Place ship
        ships.add(ship);
        for (Position pos : ship.getAllPositions()) {
            positionToShip.put(pos, ship);
        }

        System.out.println("Ship placed: " + ship.getType() + " at " + ship.getStart() +
                ", orientation: " + ship.getOrientation() +
                ", positions: " + ship.getAllPositions().size());
        return true;
    }

    public Ship getShipAt(Position pos) {
        return positionToShip.get(pos);
    }

    public Board.ShotResult shoot(Position pos) {
        if (shots.contains(pos)) {
            return ShotResult.ALREADY_SHOT;
        }

        shots.add(pos);

        Ship ship = positionToShip.get(pos);
        if (ship != null) {
            boolean hit = ship.hit(pos);
            if (hit && ship.isSunk()) {
                return ShotResult.SUNK;
            }
            return ShotResult.HIT;
        }

        return ShotResult.MISS;
    }

    public boolean allShipsSunk() {
        return ships.stream().allMatch(Ship::isSunk);
    }

    public boolean hasBeenShot(Position pos) {
        return shots.contains(pos);
    }

    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    public Set<Position> getShots() {
        return Collections.unmodifiableSet(shots);
    }

    public enum ShotResult {
        HIT, MISS, SUNK, ALREADY_SHOT
    }
}