package com.cvc.batalla_naval.Model;

import java.util.ArrayList;
import java.util.List;

/**
 * Main game model that manages the game logic and state.
 */
public class GameModel {
    private Player humanPlayer;
    private ComputerPlayer computerPlayer;
    private GameState.GamePhase currentPhase;
    private boolean humanTurn;
    private int turnCount;
    private List<GameObserver> observers;

    public GameModel(String playerName) {
        this.humanPlayer = new Player(playerName);
        this.computerPlayer = new ComputerPlayer();
        this.currentPhase = GameState.GamePhase.SHIP_PLACEMENT;
        this.humanTurn = true;
        this.turnCount = 0;
        this.observers = new ArrayList<>();

        // Place computer ships randomly
        placeComputerShips();
    }

    private void placeComputerShips() {
        for (ShipType type : ShipType.values()) {
            for (int i = 0; i < type.getQuantity(); i++) {
                boolean placed = false;
                while (!placed) {
                    try {
                        Position pos = computerPlayer.generateRandomPosition();
                        Orientation orientation = computerPlayer.generateRandomOrientation();
                        Ship ship = new Ship(type, pos, orientation);
                        computerPlayer.placeShip(ship);
                        placed = true;
                    } catch (InvalidPlacementException e) {
                        // Try again with different position/orientation
                    }
                }
            }
        }
    }

    /**
     * Places a ship for the human player.
     */
    public void placeHumanShip(ShipType type, Position position, Orientation orientation)
            throws InvalidPlacementException {
        Ship ship = new Ship(type, position, orientation);
        humanPlayer.placeShip(ship);

        // Check if all ships are placed
        if (allHumanShipsPlaced()) {
            currentPhase = GameState.GamePhase.BATTLE;
            notifyObservers(new GameEvent(GameEvent.EventType.PHASE_CHANGED, null));
        }
    }

    private boolean allHumanShipsPlaced() {
        int totalShips = 0;
        for (ShipType type : ShipType.values()) {
            totalShips += type.getQuantity();
        }
        return humanPlayer.getBoard().getShips().size() >= totalShips;
    }

    /**
     * Human player fires a shot.
     */
    public ShotResult humanFireShot(Position position) throws InvalidShotException {
        if (currentPhase != GameState.GamePhase.BATTLE || !humanTurn) {
            throw new IllegalStateException("Not human's turn");
        }

        Board computerBoard = computerPlayer.getBoard();
        Board.ShotResult result = computerBoard.fireShot(position);

        // Record the shot
        boolean hit = result != Board.ShotResult.MISS;
        humanPlayer.recordShot(hit);

        if (hit) {
            // Check if ship was sunk
            if (result == Board.ShotResult.SUNK) {
                humanPlayer.addSinkBonus(500);
                computerPlayer.resetHuntingMode();
            } else {
                computerPlayer.setLastHit(position);
            }
        }

        turnCount++;

        // Check if game is over
        if (computerBoard.allShipsSunk()) {
            currentPhase = GameState.GamePhase.GAME_OVER;
            humanPlayer.addSinkBonus(1000); // Victory bonus
            notifyObservers(new GameEvent(GameEvent.EventType.GAME_OVER, null));
        } else if (!hit) {
            // Switch turn if miss
            humanTurn = false;
            notifyObservers(new GameEvent(GameEvent.EventType.TURN_CHANGED, null));
        }

        return result;
    }

    /**
     * Computer player fires a shot.
     */
    public Position computerFireShot() throws InvalidShotException {
        if (currentPhase != GameState.GamePhase.BATTLE || humanTurn) {
            throw new IllegalStateException("Not computer's turn");
        }

        Board humanBoard = humanPlayer.getBoard();
        Position shotPosition = computerPlayer.calculateNextShot(humanBoard);

        Board.ShotResult result = humanBoard.fireShot(shotPosition);

        // Record the shot
        boolean hit = result != Board.ShotResult.MISS;

        if (hit) {
            computerPlayer.setLastHit(shotPosition);
            if (result == Board.ShotResult.SUNK) {
                computerPlayer.resetHuntingMode();
            }
        }

        turnCount++;

        // Check if game is over
        if (humanBoard.allShipsSunk()) {
            currentPhase = GameState.GamePhase.GAME_OVER;
            notifyObservers(new GameEvent(GameEvent.EventType.GAME_OVER, null));
        } else if (!hit) {
            // Switch turn if miss
            humanTurn = true;
            notifyObservers(new GameEvent(GameEvent.EventType.TURN_CHANGED, null));
        }

        return shotPosition;
    }

    /**
     * Gets the current game state for serialization.
     */
    public GameState getGameState() {
        return new GameState(humanPlayer, computerPlayer, currentPhase, humanTurn, turnCount);
    }

    /**
     * Loads a saved game state.
     */
    public void loadGameState(GameState gameState) {
        this.humanPlayer = gameState.getHumanPlayer();
        this.computerPlayer = (ComputerPlayer) gameState.getComputerPlayer();
        this.currentPhase = gameState.getCurrentPhase();
        this.humanTurn = gameState.isHumanTurn();
        this.turnCount = gameState.getTurnCount();

        notifyObservers(new GameEvent(GameEvent.EventType.GAME_LOADED, null));
    }

    // Observer pattern methods
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(GameEvent event) {
        for (GameObserver observer : observers) {
            observer.update(event);
        }
    }

    // Getters
    public Player getHumanPlayer() { return humanPlayer; }
    public ComputerPlayer getComputerPlayer() { return computerPlayer; }
    public GameState.GamePhase getCurrentPhase() { return currentPhase; }
    public boolean isHumanTurn() { return humanTurn; }
    public int getTurnCount() { return turnCount; }
    public boolean isGameOver() {
        return currentPhase == GameState.GamePhase.GAME_OVER;
    }
}