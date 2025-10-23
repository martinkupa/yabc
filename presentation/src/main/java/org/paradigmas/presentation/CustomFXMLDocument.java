package org.paradigmas.presentation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.IOException;

/**
 * Handles common logic for fxml defined documents.
 */
@NotNullByDefault
public abstract class CustomFXMLDocument extends Group {
    protected static void resize(Scene scene, int width, int height, boolean isResizeable) {
        Stage stage = (Stage) scene.getWindow();
        stage.hide();
        stage.setResizable(isResizeable);
        scene.getWindow().setHeight(height);
        scene.getWindow().setWidth(width);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Loads the document's definition from the specified fxml file onto the current object.
     * After invocation @FXML annotated fields will have been populated.
     *
     * @param documentName The name of the fxml file (without the extension).
     * @throws IOException If the file could not be loaded.
     */
    protected void loadFromFXML(String documentName) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("ui/" + documentName + ".fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setController(this);

        fxmlLoader.load();
    }

    /**
     * Called before the document comes into view.
     *
     * @param scene The scene on which the document is displayed.
     */
    public abstract void shown(Scene scene);

    /**
     * Called after the document comes out of view.
     *
     * @param scene The scene on which the document is displayed.
     */
    public abstract void hiddden(Scene scene);
}
