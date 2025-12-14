package com.cvc.batalla_naval.view;

import com.cvc.batalla_naval.model.Ship;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.image.ImageView;
import java.util.HashMap;
import java.util.Map;

public class ShipImageLoader {

    private static final Map<String, Image> imageCache = new HashMap<>();

    public static Pane createShipView(Ship ship, boolean damaged) {
        String orientation = ship.getOrientation() == Ship.Orientation.HORIZONTAL ? "H" : "V";
        String direction = getDirection(ship);
        String damageState = damaged ? "D_I" : "LD";

        if (ship.getOrientation() == Ship.Orientation.VERTICAL) {
            damageState = damaged ? "S_I" : "LS";
        }

        String basePath = getBasePath(ship.getType(), orientation, damageState);

        if (ship.getType() == Ship.Type.FRAGATA) {
            // Fragata tiene solo 1 segmento
            Image image = loadImage(basePath + "/1.png");
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(40);
            imageView.setFitHeight(40);
            return new Pane(imageView);
        } else {
            int segments = ship.getType().getSize();
            Pane container = createContainer(ship.getOrientation());

            for (int i = 1; i <= segments; i++) {
                String imagePath = basePath + "/" + i + ".png";
                Image segmentImage = loadImage(imagePath);
                ImageView segmentView = new ImageView(segmentImage);
                segmentView.setFitWidth(40);
                segmentView.setFitHeight(40);

                container.getChildren().add(segmentView);
            }

            return container;
        }
    }

    private static Pane createContainer(Ship.Orientation orientation) {
        if (orientation == Ship.Orientation.HORIZONTAL) {
            HBox hbox = new HBox();
            hbox.setSpacing(0);
            return hbox;
        } else {
            VBox vbox = new VBox();
            vbox.setSpacing(0);
            return vbox;
        }
    }

    private static String getBasePath(Ship.Type type, String orientation, String damageState) {
        return switch (type) {
            case PORTAAVIONES -> "/com/cvc/batalla_naval/images/portavion_" + orientation + "_" + damageState;
            case SUBMARINO -> "/com/cvc/batalla_naval/images/submarino_" + orientation + "_" + damageState;
            case DESTRUCTOR -> "/com/cvc/batalla_naval/images/destructor_" + orientation + "_" + damageState;
            case FRAGATA -> "/com/cvc/batalla_naval/images/fragata_" + orientation + "_" + damageState;
        };
    }

    private static String getDirection(Ship ship) {
        // Por defecto, asumimos izquierda-derecha o arriba-abajo
        // Se puede extender para determinar dirección basada en posición
        return "LD";
    }

    private static Image loadImage(String path) {
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        try {
            Image image = new Image(ShipImageLoader.class.getResourceAsStream(path));
            imageCache.put(path, image);
            return image;
        } catch (Exception e) {
            System.err.println("Error cargando imagen: " + path);
            // Crear imagen de placeholder
            return createPlaceholderImage();
        }
    }

    private static Image createPlaceholderImage() {
        javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas(40, 40);
        javafx.scene.canvas.GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(javafx.scene.paint.Color.GRAY);
        gc.fillRect(0, 0, 40, 40);
        return canvas.snapshot(null, null);
    }

    public static Image getWaterImage() {
        return loadImage("/com/cvc/batalla_naval/images/agua.png");
    }

    public static Image getHitMarker() {
        return loadImage("/com/cvc/batalla_naval/images/tocado.png");
    }

    public static Image getSunkMarker() {
        return loadImage("/com/cvc/batalla_naval/images/hundido.png");
    }
}