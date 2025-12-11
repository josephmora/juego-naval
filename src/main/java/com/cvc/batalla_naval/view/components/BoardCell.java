package com.cvc.batalla_naval.view.components;

import com.cvc.batalla_naval.Model.CellState;
import com.cvc.batalla_naval.Model.Orientation;
import com.cvc.batalla_naval.Model.ShipType;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Represents a single cell on the game board with JavaFX Shapes.
 * Implements 2D graphics as required by the rubric.
 */
public class BoardCell extends StackPane {
    private static final int CELL_SIZE = 40;

    private final Rectangle background;
    private final ImageView shipImageView;
    private final Shape hitIndicator;
    private final Shape sunkIndicator;
    private final Shape missIndicator;

    private CellState currentState;

    public BoardCell() {
        this.currentState = CellState.EMPTY;

        setPrefSize(CELL_SIZE, CELL_SIZE);
        setStyle("-fx-border-color: #1e3a8a; -fx-border-width: 0.5;");

        // Create background (water)
        background = new Rectangle(CELL_SIZE, CELL_SIZE);
        background.setFill(Color.web("#60a5fa")); // Light blue

        // Create image view for ship PNGs
        shipImageView = new ImageView();
        shipImageView.setFitWidth(CELL_SIZE);
        shipImageView.setFitHeight(CELL_SIZE);
        shipImageView.setVisible(false);

        // Create hit indicator (red circle)
        hitIndicator = new Circle(CELL_SIZE / 3);
        hitIndicator.setFill(Color.RED);
        hitIndicator.setStroke(Color.DARKRED);
        hitIndicator.setStrokeWidth(2);
        hitIndicator.setVisible(false);

        // Create sunk indicator (black X)
        Line line1 = new Line(5, 5, CELL_SIZE - 5, CELL_SIZE - 5);
        Line line2 = new Line(CELL_SIZE - 5, 5, 5, CELL_SIZE - 5);
        line1.setStroke(Color.BLACK);
        line1.setStrokeWidth(3);
        line2.setStroke(Color.BLACK);
        line2.setStrokeWidth(3);
        sunkIndicator = new Group(line1, line2);
        sunkIndicator.setVisible(false);

        // Create miss indicator (blue circle with waves)
        missIndicator = createMissIndicator();
        missIndicator.setVisible(false);

        getChildren().addAll(background, shipImageView, missIndicator, hitIndicator, sunkIndicator);
    }

    private Shape createMissIndicator() {
        Group waves = new Group();

        // Create concentric circles for wave effect
        for (int i = 0; i < 3; i++) {
            Circle wave = new Circle(CELL_SIZE / 4 + i * 3);
            wave.setCenterX(CELL_SIZE / 2);
            wave.setCenterY(CELL_SIZE / 2);
            wave.setFill(Color.TRANSPARENT);
            wave.setStroke(Color.web("#1d4ed8")); // Dark blue
            wave.setStrokeWidth(1);
            wave.getStrokeDashArray().addAll(2.0, 2.0);
            waves.getChildren().add(wave);
        }

        // Add water drop in center
        Circle drop = new Circle(CELL_SIZE / 8);
        drop.setCenterX(CELL_SIZE / 2);
        drop.setCenterY(CELL_SIZE / 2);
        drop.setFill(Color.web("#3b82f6")); // Medium blue

        waves.getChildren().add(drop);
        return waves;
    }

    /**
     * Updates the cell appearance based on state.
     */
    public void updateState(CellState state, ShipType shipType, Orientation orientation) {
        this.currentState = state;

        // Reset all indicators
        shipImageView.setVisible(false);
        hitIndicator.setVisible(false);
        sunkIndicator.setVisible(false);
        missIndicator.setVisible(false);

        // Update based on state
        switch (state) {
            case EMPTY:
                background.setFill(Color.web("#60a5fa")); // Light blue
                break;

            case SHIP:
                background.setFill(Color.web("#93c5fd")); // Lighter blue
                loadShipImage(shipType, orientation, false);
                shipImageView.setVisible(true);
                break;

            case HIT:
                background.setFill(Color.web("#fed7aa")); // Light orange
                hitIndicator.setVisible(true);
                if (shipType != null) {
                    loadShipImage(shipType, orientation, true);
                    shipImageView.setVisible(true);
                }
                break;

            case MISS:
                background.setFill(Color.web("#bfdbfe")); // Very light blue
                missIndicator.setVisible(true);
                break;

            case SUNK:
                background.setFill(Color.web("#fca5a5")); // Light red
                sunkIndicator.setVisible(true);
                if (shipType != null) {
                    loadShipImage(shipType, orientation, true);
                    shipImageView.setVisible(true);
                }
                break;
        }
    }

    private void loadShipImage(ShipType shipType, Orientation orientation, boolean damaged) {
        String imagePath = getImagePath(shipType, orientation, damaged);
        try {
            Image image = new Image(getClass().getResourceAsStream(imagePath));
            shipImageView.setImage(image);
        } catch (Exception e) {
            // If image not found, use JavaFX shapes as fallback
            shipImageView.setVisible(false);
            drawShipWithShapes(shipType, orientation, damaged);
        }
    }

    private void drawShipWithShapes(ShipType shipType, Orientation orientation, boolean damaged) {
        // Create ship shape using JavaFX primitives
        Shape shipShape = createShipShape(shipType, orientation);

        if (damaged) {
            shipShape.setFill(Color.DARKGRAY);
            shipShape.setStroke(Color.BLACK);
        } else {
            shipShape.setFill(Color.GRAY);
            shipShape.setStroke(Color.DARKGRAY);
        }

        shipShape.setStrokeWidth(1);
        getChildren().add(shipShape);
    }

    private Shape createShipShape(ShipType shipType, Orientation orientation) {
        double width = CELL_SIZE;
        double height = CELL_SIZE;

        if (orientation == Orientation.HORIZONTAL) {
            width = CELL_SIZE * shipType.getSize();
        } else {
            height = CELL_SIZE * shipType.getSize();
        }

        // Create ship shape based on type
        return switch (shipType) {
            case AIRCRAFT_CARRIER -> createAircraftCarrierShape(width, height);
            case SUBMARINE -> createSubmarineShape(width, height);
            case DESTROYER -> createDestroyerShape(width, height);
            case FRIGATE -> createFrigateShape(width, height);
        };
    }

    private Shape createAircraftCarrierShape(double width, double height) {
        // Aircraft carrier with flight deck
        Polygon hull = new Polygon();
        hull.getPoints().addAll(
                0.0, height * 0.7,
                width, height * 0.7,
                width * 0.9, height,
                width * 0.1, height
        );

        // Flight deck
        Rectangle deck = new Rectangle(width * 0.8, height * 0.3);
        deck.setX(width * 0.1);
        deck.setY(height * 0.2);

        Group ship = new Group(hull, deck);
        return ship;
    }

    private Shape createSubmarineShape(double width, double height) {
        // Submarine shape (ellipse)
        Ellipse hull = new Ellipse(width / 2, height / 2, width * 0.4, height * 0.3);

        // Conning tower
        Rectangle tower = new Rectangle(width * 0.3, height * 0.4);
        tower.setX(width * 0.35);
        tower.setY(height * 0.1);

        Group ship = new Group(hull, tower);
        return ship;
    }

    private Shape createDestroyerShape(double width, double height) {
        // Destroyer shape (simple rectangle with details)
        Rectangle hull = new Rectangle(width, height * 0.6);
        hull.setY(height * 0.2);

        // Bridge
        Rectangle bridge = new Rectangle(width * 0.4, height * 0.4);
        bridge.setX(width * 0.3);

        Group ship = new Group(hull, bridge);
        return ship;
    }

    private Shape createFrigateShape(double width, double height) {
        // Frigate shape (small ship)
        Polygon hull = new Polygon();
        hull.getPoints().addAll(
                0.0, height * 0.8,
                width, height * 0.8,
                width * 0.8, height,
                width * 0.2, height
        );

        return hull;
    }

    private String getImagePath(ShipType shipType, Orientation orientation, boolean damaged) {
        String basePath = "/images/";
        String orientationChar = (orientation == Orientation.HORIZONTAL) ? "H" : "V";
        String damageChar = damaged ? "D" : "L";

        return switch (shipType) {
            case AIRCRAFT_CARRIER -> basePath + "portavion_" + orientationChar + "_" + damageChar + ".png";
            case SUBMARINE -> basePath + "submarino_" + orientationChar + "_" + damageChar + ".png";
            case DESTROYER -> basePath + "destructor_" + orientationChar + "_" + damageChar + ".png";
            case FRIGATE -> basePath + "fragata_" + orientationChar + "_" + damageChar + ".png";
        };
    }

    // Getters
    public CellState getCurrentState() { return currentState; }
    public int getCellSize() { return CELL_SIZE; }
}