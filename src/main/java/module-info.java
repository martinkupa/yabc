module org.presentacion {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.presentacion to javafx.fxml;
    exports org.presentacion;
}