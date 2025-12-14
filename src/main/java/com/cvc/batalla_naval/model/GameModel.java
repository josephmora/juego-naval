package com.cvc.batalla_naval.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameModel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Player humanPlayer;
    private ComputerPlayer computerPlayer;
    private boolean humanTurn;
    private boolean gameOver;
    private final List<GameListener> listeners;

    public GameModel(String playerName) {
        this.humanPlayer = new Player(playerName);
        this.computerPlayer = new ComputerPlayer();
        this.humanTurn = true;
        this.gameOver = false;
        this.listeners = new ArrayList<>();
        placeHumanShipsRandomly();
    }

    private void placeHumanShipsRandomly() {
        Random random = new Random();
        Ship.Type[] shipTypes = Ship.Type.values();

        for (Ship.Type type : shipTypes) {
            int count = getShipCount(type);

            for (int i = 0; i < count; i++) {
                boolean placed = false;
                int attempts = 0;

                while (!placed && attempts < 100) {
                    int x = random.nextInt(Board.SIZE);
                    int y = random.nextInt(Board.SIZE);
                    Ship.Orientation orientation = random.nextBoolean() ?
                            Ship.Orientation.HORIZONTAL : Ship.Orientation.VERTICAL;

                    Ship.Direction direction;
                    if (orientation == Ship.Orientation.HORIZONTAL) {
                        direction = random.nextBoolean() ?
                                Ship.Direction.LEFT_TO_RIGHT : Ship.Direction.RIGHT_TO_LEFT;
                    } else {
                        direction = random.nextBoolean() ?
                                Ship.Direction.TOP_TO_BOTTOM : Ship.Direction.BOTTOM_TO_TOP;
                    }

                    try {
                        Ship ship = new Ship(type, new Position(x, y), orientation, direction);
                        placeHumanShip(type, new Position(x, y), orientation, direction);
                        placed = true;
                    } catch (Exception e) {
                        // Intenta de nuevo con diferentes coordenadas
                        attempts++;
                    }
                }

                if (!placed) {
                    System.err.println("Warning: Could not place human ship: " + type);
                }
            }
        }

        System.out.println("Human ships placed: " + humanPlayer.getBoard().getShips().size());
    }

    private int getShipCount(Ship.Type type) {
        switch (type) {
            case PORTAAVIONES: return 1;
            case SUBMARINO: return 2;
            case DESTRUCTOR: return 3;
            case FRAGATA: return 4;
            default: return 0;
        }
    }

    /**
     * Coloca un barco para el jugador humano.
     */
    public boolean placeHumanShip(Ship.Type type, Position position,
                                  Ship.Orientation orientation, Ship.Direction direction) {
        try {
            Ship ship = new Ship(type, position, orientation, direction);
            return humanPlayer.placeShip(ship);
        } catch (Exception e) {
            return false;
        }
    }

    public Board.ShotResult humanShoot(Position pos) {
        if (!humanTurn || gameOver) {
            return Board.ShotResult.ALREADY_SHOT;
        }

        Board.ShotResult result = humanPlayer.shoot(computerPlayer, pos);
        computerPlayer.recordShotResult(pos, result);

        if (result == Board.ShotResult.MISS) {
            humanTurn = false;
            notifyListeners("Turno de la computadora");
        } else if (result == Board.ShotResult.HIT || result == Board.ShotResult.SUNK) {
            notifyListeners("¡" + (result == Board.ShotResult.SUNK ? "HUNDIDO" : "TOCADO") + "!");
        }

        checkGameOver();
        return result;
    }

    public void computerShoot() {
        Position shot = computerPlayer.makeMove(humanPlayer);
        Board.ShotResult result = computerPlayer.shoot(humanPlayer, shot);

        notifyListeners("Computadora dispara en " + shot + ": " +
                (result == Board.ShotResult.MISS ? "AGUA" :
                        result == Board.ShotResult.HIT ? "TOCADO" : "HUNDIDO"));

        if (result == Board.ShotResult.MISS) {
            humanTurn = true;
            notifyListeners("Tu turno");
        } else {
            // La computadora sigue disparando
            computerShoot();
        }

        checkGameOver();
    }

    private void checkGameOver() {
        if (humanPlayer.getBoard().allShipsSunk()) {
            gameOver = true;
            notifyListeners("¡LA COMPUTADORA GANÓ!");
        } else if (computerPlayer.getBoard().allShipsSunk()) {
            gameOver = true;
            humanPlayer.getScore(); // Ya tiene bonus por hundimientos
            notifyListeners("¡GANASTE! Puntuación: " + humanPlayer.getScore());
        }
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(String message) {
        for (GameListener listener : listeners) {
            listener.onGameEvent(message);
        }
    }

    // Getters
    public Player getHumanPlayer() { return humanPlayer; }
    public ComputerPlayer getComputerPlayer() { return computerPlayer; }
    public boolean isHumanTurn() { return humanTurn; }
    public boolean isGameOver() { return gameOver; }

    public interface GameListener {
        void onGameEvent(String message);
    }
}