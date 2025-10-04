package org.paradigmas.presentation;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

public class MenuDocument extends CustomFXMLDocument {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 550;
    @FXML private Button exitButton;
    @FXML private Button gameButton1;
    @FXML private Button gameButton2;

    public MenuDocument(EventHandler<MouseEvent> handleOnePlayerClick,
                        EventHandler<MouseEvent> handleTwoPlayerClick,
                        EventHandler<MouseEvent> handleExitButtonClick) {
        loadFromFXML("menu");
        gameButton1.setOnMouseClicked(handleOnePlayerClick);
        gameButton2.setOnMouseClicked(handleTwoPlayerClick);
        exitButton.setOnMouseClicked(handleExitButtonClick);
    }

    @Override
    public void shown(Scene scene) {
        scene.setFill(Color.WHITE);
        CustomFXMLDocument.resize(scene, WIDTH, HEIGHT, false);
        System.out.println("Shown menudocument");
    }

    @Override
    public void hiddden(Scene scene) {
        System.out.println("Hidden menudocument");
    }
}
