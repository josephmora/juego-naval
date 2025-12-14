package com.cvc.batalla_naval.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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
    }

    public boolean placeHumanShip(Ship ship) {
        return humanPlayer.placeShip(ship);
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
        if (humanPlayer.hasLost()) {
            gameOver = true;
            notifyListeners("¡LA COMPUTADORA GANÓ!");
        } else if (computerPlayer.hasLost()) {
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