package com.cvc.batalla_naval.view;

import com.cvc.batalla_naval.model.CellState;
import com.cvc.batalla_naval.model.Ship;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BoardCell extends StackPane {
    private static final int CELL_SIZE = 40;

    private final Rectangle background;
    private Pane shipContainer;
    private CellState currentState;
    private Ship ship;

    public BoardCell() {
        this.currentState = CellState.EMPTY;

        setPrefSize(CELL_SIZE, CELL_SIZE);
        setStyle("-fx-border-color: #1e3a8a; -fx-border-width: 0.5;");

        // Fondo
        background = new Rectangle(CELL_SIZE, CELL_SIZE);
        background.setFill(Color.web("#60a5fa"));

        // Contenedor para el barco
        shipContainer = new Pane();
        shipContainer.setVisible(false);

        getChildren().addAll(background, shipContainer);
    }

    public void setShip(Ship ship) {
        this.ship = ship;
        if (ship != null) {
            // Cargar imagen del barco
            Pane shipView = ShipImageLoader.createShipView(ship, false);
            shipContainer.getChildren().clear();
            shipContainer.getChildren().add(shipView);
        }
    }

    public void updateState(CellState state) {
        this.currentState = state;

        switch (state) {
            case EMPTY:
                background.setFill(Color.web("#60a5fa"));
                shipContainer.setVisible(false);
                break;

            case SHIP:
                background.setFill(Color.web("#60a5fa"));
                shipContainer.setVisible(true);
                break;

            case HIT:
                background.setFill(Color.web("#fed7aa"));
                if (ship != null) {
                    // Mostrar barco dañado
                    Pane damagedShip = ShipImageLoader.createShipView(ship, true);
                    shipContainer.getChildren().clear();
                    shipContainer.getChildren().add(damagedShip);
                    shipContainer.setVisible(true);
                }
                break;

            case MISS:
                background.setFill(Color.web("#bfdbfe"));
                shipContainer.setVisible(false);
                // Añadir marca de agua
                break;

            case SUNK:
                background.setFill(Color.web("#fca5a5"));
                if (ship != null) {
                    // Mostrar barco hundido
                    Pane sunkShip = ShipImageLoader.createShipView(ship, true);
                    shipContainer.getChildren().clear();
                    shipContainer.getChildren().add(sunkShip);
                    shipContainer.setVisible(true);
                }
                break;
        }
    }

    public void clear() {
        ship = null;
        shipContainer.getChildren().clear();
        updateState(CellState.EMPTY);
    }

    // Getters
    public CellState getCurrentState() { return currentState; }
    public Ship getShip() { return ship; }
    public int getCellSize() { return CELL_SIZE; }
}