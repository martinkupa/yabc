package org.paradigmas.presentation;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.IOException;

@NotNullByDefault
public class MenuDocument extends CustomFXMLDocument {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 550;
    @FXML
    private Button exitButton;
    @FXML
    private Button gameButton1;
    @FXML
    private Button gameButton2;

    /**
     * Constructs a new menu.
     *
     * @param handleOnePlayerClick  Called when the gameButton1 is clicked
     * @param handleTwoPlayerClick  Called when the gameButton2 is clicked
     * @param handleExitButtonClick Called when the exitButton is clicked
     * @throws IOException If the document could not be loaded
     */
    public MenuDocument(EventHandler<MouseEvent> handleOnePlayerClick,
                        EventHandler<MouseEvent> handleTwoPlayerClick,
                        EventHandler<MouseEvent> handleExitButtonClick) throws IOException {
        loadFromFXML("menu");
        gameButton1.setOnMouseClicked(handleOnePlayerClick);
        gameButton2.setOnMouseClicked(handleTwoPlayerClick);
        exitButton.setOnMouseClicked(handleExitButtonClick);
    }

    @Override
    public void shown(Scene scene) {
        scene.setFill(Color.WHITE);
        CustomFXMLDocument.resize(scene, WIDTH, HEIGHT, false);
    }

    @Override
    public void hiddden(Scene scene) {
    }
}
