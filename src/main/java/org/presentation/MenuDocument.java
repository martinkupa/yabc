package org.presentation;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;

public class MenuDocument extends CustomFXMLDocument {
    private static final int WIDTH = 190;
    private static final int HEIGHT = 380;
    @FXML private Button exitButton;
    @FXML private Button gameButton;

    public MenuDocument(EventHandler<MouseEvent> handleGameButtonClick, EventHandler<MouseEvent> handleExitButtonClick) {
        loadFromFXML("menu");
        gameButton.setOnMouseClicked(handleGameButtonClick);
        exitButton.setOnMouseClicked(handleExitButtonClick);
    }

    @Override
    public void shown(Scene scene) {
        CustomFXMLDocument.resize(scene, WIDTH, HEIGHT, false);
        System.out.println("Shown menudocument");
    }

    @Override
    public void hiddden(Scene scene) {
        System.out.println("Hidden menudocument");
    }
}
