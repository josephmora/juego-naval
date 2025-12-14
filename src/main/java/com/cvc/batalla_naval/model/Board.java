package com.cvc.batalla_naval.model;

import java.io.Serializable;
import java.util.*;

public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int SIZE = 10;

    private final List<Ship> ships;
    private final Set<Position> shots;
    private final Map<Position, Ship> positionToShip;

    public Board() {
        this.ships = new ArrayList<>();
        this.shots = new HashSet<>();
        this.positionToShip = new HashMap<>();
    }

    public boolean placeShip(Ship ship) {
        // Verificar límites
        Position start = ship.getStart();
        int size = ship.getType().getSize();

        if (ship.getOrientation() == Ship.Orientation.HORIZONTAL) {
            if (start.getX() + size > SIZE) return false;
        } else {
            if (start.getY() + size > SIZE) return false;
        }

        // Verificar superposición
        for (Position pos : ship.getAllPositions()) {
            if (positionToShip.containsKey(pos)) {
                return false;
            }
        }

        // Colocar barco
        ships.add(ship);
        for (Position pos : ship.getAllPositions()) {
            positionToShip.put(pos, ship);
        }
        return true;
    }

    public ShotResult shoot(Position pos) {
        if (shots.contains(pos)) {
            return ShotResult.ALREADY_SHOT;
        }

        shots.add(pos);

        Ship ship = positionToShip.get(pos);
        if (ship != null) {
            boolean hit = ship.hit(pos);
            return ship.isSunk() ? ShotResult.SUNK : ShotResult.HIT;
        }

        return ShotResult.MISS;
    }

    public boolean allShipsSunk() {
        return ships.stream().allMatch(Ship::isSunk);
    }

    public boolean hasBeenShot(Position pos) {
        return shots.contains(pos);
    }

    public Ship getShipAt(Position pos) {
        return positionToShip.get(pos);
    }

    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    public Set<Position> getShots() {
        return Collections.unmodifiableSet(shots);
    }

    public CellState getCellState(Position pos) {
        if (hasBeenShot(pos)) {
            Ship ship = getShipAt(pos);
            if (ship != null) {
                return ship.isSunk() ? CellState.SUNK : CellState.HIT;
            } else {
                return CellState.MISS;
            }
        } else {
            Ship ship = getShipAt(pos);
            return ship != null ? CellState.SHIP : CellState.EMPTY;
        }
    }

    public enum ShotResult {
        HIT, MISS, SUNK, ALREADY_SHOT
    }
}