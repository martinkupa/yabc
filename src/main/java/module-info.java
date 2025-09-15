module org.presentation {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires org.jetbrains.annotations;

    opens org.presentation to javafx.fxml;
    exports org.presentation;
}