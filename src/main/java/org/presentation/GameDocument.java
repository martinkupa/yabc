package org.presentation;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

public class GameDocument extends CustomFXMLDocument {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    /** In ms/frame */
    private static final double FRAME_RATE = 1000/60f;

    private final Timeline timeline;
    @FXML private Button menuButton;


    public GameDocument(EventHandler<MouseEvent> handleMenuButtonClick) {
        this.timeline = new Timeline(new KeyFrame(Duration.millis(FRAME_RATE), e -> System.out.println("test")));
        timeline.setCycleCount(Timeline.INDEFINITE);
        loadFromFXML("game");
        menuButton.setOnMouseClicked(handleMenuButtonClick);
    }

    @Override
    public void shown(Scene scene) {
        CustomFXMLDocument.resize(scene, WIDTH, HEIGHT, false);
        System.out.println("Shown gamedocument");
        timeline.playFromStart();
    }

    @Override
    public void hiddden(Scene scene) {
        System.out.println("Hidden gamedocument");
        timeline.stop();
    }
}