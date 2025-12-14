package com.cvc.batalla_naval.model;

import java.io.Serializable;
import java.util.*;

public class ComputerPlayer extends Player implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Random random;
    private Position lastHit;
    private boolean huntingMode;
    private final List<Position> pendingTargets;

    public ComputerPlayer() {
        super("Computadora");
        this.random = new Random();
        this.huntingMode = false;
        this.pendingTargets = new ArrayList<>();
        placeShipsRandomly();
    }

    private void placeShipsRandomly() {
        List<Ship.Type> shipsToPlace = new ArrayList<>();

        // Añadir barcos según las reglas
        shipsToPlace.add(Ship.Type.PORTAAVIONES); // 1
        shipsToPlace.add(Ship.Type.SUBMARINO);    // 2
        shipsToPlace.add(Ship.Type.SUBMARINO);
        shipsToPlace.add(Ship.Type.DESTRUCTOR);   // 3
        shipsToPlace.add(Ship.Type.DESTRUCTOR);
        shipsToPlace.add(Ship.Type.DESTRUCTOR);
        shipsToPlace.add(Ship.Type.FRAGATA);      // 4
        shipsToPlace.add(Ship.Type.FRAGATA);
        shipsToPlace.add(Ship.Type.FRAGATA);
        shipsToPlace.add(Ship.Type.FRAGATA);

        for (Ship.Type type : shipsToPlace) {
            boolean placed = false;
            int attempts = 0;

            while (!placed && attempts < 100) {
                int x = random.nextInt(Board.SIZE);
                int y = random.nextInt(Board.SIZE);
                Ship.Orientation orientation = random.nextBoolean() ?
                        Ship.Orientation.HORIZONTAL : Ship.Orientation.VERTICAL;

                Ship ship = new Ship(type, new Position(x, y), orientation);
                placed = placeShip(ship);
                attempts++;
            }
        }
    }

    public Position makeMove(Player opponent) {
        // Si hay objetivos pendientes, disparar a ellos
        if (!pendingTargets.isEmpty()) {
            return pendingTargets.remove(0);
        }

        // Si estamos en modo caza y tenemos un último golpe
        if (huntingMode && lastHit != null) {
            Position smartShot = findAdjacentTarget(opponent.getBoard());
            if (smartShot != null) {
                return smartShot;
            }
        }

        // Disparo aleatorio
        List<Position> available = new ArrayList<>();
        for (int x = 0; x < Board.SIZE; x++) {
            for (int y = 0; y < Board.SIZE; y++) {
                Position pos = new Position(x, y);
                if (!opponent.getBoard().hasBeenShot(pos)) {
                    available.add(pos);
                }
            }
        }

        return available.get(random.nextInt(available.size()));
    }

    private Position findAdjacentTarget(Board board) {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        List<Position> candidates = new ArrayList<>();

        for (int[] dir : directions) {
            int newX = lastHit.getX() + dir[0];
            int newY = lastHit.getY() + dir[1];

            if (newX >= 0 && newX < Board.SIZE && newY >= 0 && newY < Board.SIZE) {
                Position candidate = new Position(newX, newY);
                if (!board.hasBeenShot(candidate)) {
                    candidates.add(candidate);
                }
            }
        }

        if (!candidates.isEmpty()) {
            return candidates.get(random.nextInt(candidates.size()));
        }
        return null;
    }

    public void recordShotResult(Position pos, Board.ShotResult result) {
        if (result == Board.ShotResult.HIT) {
            lastHit = pos;
            huntingMode = true;

            // Añadir posiciones adyacentes como objetivos
            addAdjacentTargets(pos);
        } else if (result == Board.ShotResult.SUNK) {
            huntingMode = false;
            lastHit = null;
            pendingTargets.clear();
        } else if (result == Board.ShotResult.MISS && pendingTargets.isEmpty()) {
            huntingMode = false;
        }
    }

    private void addAdjacentTargets(Position pos) {
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int[] dir : directions) {
            int newX = pos.getX() + dir[0];
            int newY = pos.getY() + dir[1];

            if (newX >= 0 && newX < Board.SIZE && newY >= 0 && newY < Board.SIZE) {
                pendingTargets.add(new Position(newX, newY));
            }
        }
    }
}