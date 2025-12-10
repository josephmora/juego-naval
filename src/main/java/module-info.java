module com.cvc.batalla_naval {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.cvc.batalla_naval to javafx.fxml;
    exports com.cvc.batalla_naval;
}