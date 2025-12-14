module com.cvc.batalla_naval {
    requires javafx.controls;
    requires javafx.fxml;

    // Abre los paquetes que contienen clases que JavaFX necesita instanciar/reflejar
    opens com.cvc.batalla_naval to javafx.fxml;
    opens com.cvc.batalla_naval.controller to javafx.fxml;
    opens com.cvc.batalla_naval.view to javafx.fxml;
    opens com.cvc.batalla_naval.model to javafx.fxml;

    opens com.cvc.batalla_naval.images to javafx.graphics;



    // Exporta los paquetes que necesitan ser accesibles desde otros módulos
    exports com.cvc.batalla_naval;
    exports com.cvc.batalla_naval.controller;
    exports com.cvc.batalla_naval.view;
    exports com.cvc.batalla_naval.model;
}