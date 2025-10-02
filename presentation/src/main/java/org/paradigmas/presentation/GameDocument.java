package org.paradigmas.presentation;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import javafx.util.Pair;
import org.paradigmas.model.*;

import java.util.*;

public class GameDocument extends CustomFXMLDocument {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 640;

    private GameWorld world;
    private GameRenderer gameRenderer;
    /** In ms/frame */
    private static final double FRAME_RATE = 1000/60f;
    private long lastUpdate;
    private final Timeline timeline;
    @FXML private Button menuButton;

    private final SoundManager sounds;

    private StackPane finalScreen;
    private Label finalScreenLabel;
    private Button finalScreenButton;
    private final EventHandler<MouseEvent> handleMenuButtonClick;

    private final Map<KeyCode, Pair<Integer, PlayerAction>> controls;

    public GameDocument(EventHandler<MouseEvent> handleMenuButtonClick) {
        this.handleMenuButtonClick = handleMenuButtonClick;
        this.timeline = new Timeline(new KeyFrame(Duration.millis(FRAME_RATE), e -> renderGame()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        loadFromFXML("game");

        this.menuButton.setOnMouseClicked(handleMenuButtonClick);

        this.lastUpdate = System.nanoTime();
        this.sounds = new SoundManager();

        this.gameRenderer = new GameRenderer();
        createFinalScreen();
        this.controls = new HashMap<>();
        initControls();
    }


    @Override
    public void shown(Scene scene) {
        scene.setFill(Color.BLACK);
        world.addGameEventListener(event -> {
            switch (event) {
                case SHOOT -> sounds.play(SoundManager.Sound.SHOOT);
                case TANK_DESTROYED -> sounds.play(SoundManager.Sound.TANK_DESTROYED);
                case BASE_DESTROYED -> sounds.play(SoundManager.Sound.BASE_DESTROYED);
                case ARMOR_HIT -> sounds.play(SoundManager.Sound.ARMOR_HIT);
                case STEEL_HIT -> sounds.play(SoundManager.Sound.STEEL_HIT);
                case BRICK_DESTROYED -> sounds.play(SoundManager.Sound.BRICK_DESTROYED);
            }
        });

        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        sounds.startMusic();
        CustomFXMLDocument.resize(scene, WIDTH, HEIGHT, false);
        System.out.println("Shown gamedocument");
        timeline.playFromStart();
        this.setFocusTraversable(true);
        this.requestFocus();
    }

    @Override
    public void hiddden(Scene scene) {
        System.out.println("Hidden gamedocument");
        sounds.stopMusic();
        timeline.stop();
        scene.removeEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        this.world = null;
    }

    private void renderGame() {
        long now = System.nanoTime();
        if (lastUpdate > 0) {
            double deltaTime = (now - lastUpdate) /1_000_000_000.0;
            world.advance(deltaTime);
        }
        lastUpdate = now;

        // revisar estados de juego
        if (world.isGameWon()) {
            timeline.stop();
            showFinalScreen("VICTORIA"); // true -> botón vuelve al menú
            return;
        }

        if (world.isGameLost()) {
            System.out.println("perdiste");
            timeline.stop();
            showFinalScreen("GAME OVER");
            return;
        }

        this.getChildren().clear();
        gameRenderer.render(this, world);

    }

    private void createFinalScreen() {
        finalScreen = new StackPane();
        finalScreen.setPrefSize(WIDTH, HEIGHT);

        finalScreen.setStyle("-fx-background-color: rgba(0,0,0,0.65);");
        finalScreenLabel = new Label();
        finalScreenLabel.setFont(new Font(48));
        finalScreenLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        finalScreenButton = new Button("Volver al menú");
        finalScreenButton.setMinWidth(180);

        VBox vbox = new VBox(20, finalScreenLabel, finalScreenButton);
        vbox.setMouseTransparent(false);
        vbox.setMaxWidth(400);
        vbox.setStyle("-fx-alignment: center;");
        finalScreen.getChildren().add(vbox);

    }


    private void showFinalScreen(String text) {
        finalScreenLabel.setText(text);
        finalScreenButton.setOnMouseClicked(evt -> {
            handleMenuButtonClick.handle(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED, 0,0,0,0,
                    null, 1, false, false, false, false,
                    false, false, false, false, false, false, null
            ));
        });

        if (!this.getChildren().contains(finalScreen)) {
            this.getChildren().add(finalScreen);
        }
    }

    private void initControls() {
        controls.put(KeyCode.SPACE, new Pair<>(0, PlayerAction.SHOOT));
        controls.put(KeyCode.W, new Pair<>(0, PlayerAction.GO_UP));
        controls.put(KeyCode.S, new Pair<>(0, PlayerAction.GO_DOWN));
        controls.put(KeyCode.A, new Pair<>(0, PlayerAction.GO_LEFT));
        controls.put(KeyCode.D, new Pair<>(0, PlayerAction.GO_RIGHT));

        controls.put(KeyCode.ENTER, new Pair<>(1, PlayerAction.SHOOT));
        controls.put(KeyCode.UP, new Pair<>(1, PlayerAction.GO_UP));
        controls.put(KeyCode.DOWN, new Pair<>(1, PlayerAction.GO_DOWN));
        controls.put(KeyCode.LEFT, new Pair<>(1, PlayerAction.GO_LEFT));
        controls.put(KeyCode.RIGHT, new Pair<>(1, PlayerAction.GO_RIGHT));

    }

    private void onKeyPressed(KeyEvent e) {
        var action = controls.get(e.getCode());
        if (action == null)
            return;

        var player = world.getPlayerById(action.getKey());
        if (player == null)
            return;

        try {
            world.submitPlayerAction(player, action.getValue());
        } catch (ConstraintViolationException ex) {
            if (ex.cause != ConstraintViolationException.Constraint.DEAD_PLAYER_PERFORMED_ACTION)
                throw new RuntimeException(ex);
        }
    }

    public void setWorld(GameWorld world) {
        this.world = world;
    }

}
