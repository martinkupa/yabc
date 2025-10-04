package org.paradigmas.presentation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Handles common logic for fxml defined documents.
 */
public abstract class CustomFXMLDocument extends Group {
    /**
     * Loads the document's definition from the specified fxml file onto the current object.
     * After invocation @FXML annotated fields will have been populated.
     * @param documentName The name of the fxml file (without the extension).
     */
    protected void loadFromFXML(String documentName) {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("ui/" + documentName + ".fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setController(this);

        try {
            fxmlLoader.load();
        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    /**
     * Called before the document comes into view.
     * @param scene The scene on which the document is displayed.
     */
    public abstract void shown(Scene scene);

    /**
     * Called after the document comes out of view.
     * @param scene The scene on which the document is displayed.
     */
    public abstract void hiddden(Scene scene);

    protected static void resize(Scene scene, int width, int height, boolean isResizeable) {
        Stage stage = (Stage)scene.getWindow();
        stage.hide();
        stage.setResizable(isResizeable);
        scene.getWindow().setHeight(height);
        scene.getWindow().setWidth(width);
        stage.centerOnScreen();
        stage.show();
    }
}
