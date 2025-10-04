module org.paradigmas.presentation {
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires org.jetbrains.annotations;
    requires java.xml;
    requires org.paradigmas.model;
    requires javafx.media;

    opens org.paradigmas.presentation;
    exports org.paradigmas.presentation;
}