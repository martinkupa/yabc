package org.paradigmas.presentation;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javafx.util.Pair;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.paradigmas.model.*;
import org.paradigmas.model.ConstraintViolationException.Constraint;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@NotNullByDefault
public class GameDocument extends CustomFXMLDocument {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 640;
    /**
     * In ms/frame
     */
    private static final double FRAME_RATE = 1000 / 60f;

    private final GameRenderer gameRenderer;
    private final SoundManager sounds;
    private final Timeline timeline;
    private final Map<KeyCode, Pair<Integer, PlayerAction>> controls;
    @Nullable
    private GameWorld world;
    private long lastUpdate;
    @FXML
    private Button menuButton;
    @FXML
    private Group canvas;
    @FXML
    private VBox popup;
    @FXML
    private Label popupLabel;

    /**
     * Constructs a document on which to display a GameWorld.
     *
     * @param handleMenuButtonClick Called when the goBack button is clicked.
     * @throws IOException If an exception occurs when loading game resources.
     */
    public GameDocument(EventHandler<MouseEvent> handleMenuButtonClick) throws IOException {
        this.timeline = new Timeline(new KeyFrame(Duration.millis(FRAME_RATE), e -> loop()));
        this.lastUpdate = 0;
        timeline.setCycleCount(Timeline.INDEFINITE);
        loadFromFXML("game");

        this.menuButton.setOnMouseClicked(handleMenuButtonClick);

        try {
            this.sounds = new SoundManager();
        } catch (Exception e) {
            throw new IOException(e);
        }

        this.gameRenderer = new GameRenderer();
        gameRenderer.preloadAssets();
        this.controls = new HashMap<>();
        initControls();
    }


    @Override
    public void shown(Scene scene) {
        scene.setFill(Color.BLACK);
        CustomFXMLDocument.resize(scene, WIDTH, HEIGHT, false);
        if (world == null)
            return;
        popup.setVisible(false);
        world.addGameEventListener(this::onGameEvent);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        sounds.startMusic();
        this.lastUpdate = System.currentTimeMillis();
        timeline.playFromStart();
        this.setFocusTraversable(true);
        this.requestFocus();
    }

    @Override
    public void hiddden(Scene scene) {
        sounds.stopMusic();
        timeline.stop();
        scene.removeEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        this.world = null;
    }

    private void loop() {
        assert world != null;

        long now = System.currentTimeMillis();
        double deltaTime = (now - lastUpdate) / 1000.0;
        world.advance(deltaTime);
        lastUpdate = now;

        boolean gameOver = world.isGameWon() || world.isGameLost();
        if (gameOver) {
            timeline.stop();
            sounds.stopMusic();
            popupLabel.setText(world.isGameWon() ? "Victoria!" : "Game over!");
            popup.setVisible(true);
            return;
        }

        canvas.getChildren().clear();
        gameRenderer.render(canvas, world);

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
        if (world == null)
            return;

        var action = controls.get(e.getCode());
        if (action == null)
            return;

        PlayerTank player = null;
        try {
            player = world.getPlayerById(action.getKey());
        } catch (IllegalArgumentException ex) {
            return;
        }

        try {
            world.submitPlayerAction(player, action.getValue());
        } catch (ConstraintViolationException ex) {
            if (ex.cause != Constraint.DEAD_PLAYER_PERFORMED_ACTION)
                throw new RuntimeException(ex);
        }
    }

    public void setWorld(GameWorld world) {
        this.world = world;
    }

    private void onGameEvent(GameEvent event) {
        switch (event) {
            case SHOOT -> sounds.play(SoundManager.Sound.SHOOT);
            case TANK_DESTROYED -> sounds.play(SoundManager.Sound.TANK_DESTROYED);
            case BASE_DESTROYED -> sounds.play(SoundManager.Sound.BASE_DESTROYED);
            case ARMOR_HIT -> sounds.play(SoundManager.Sound.ARMOR_HIT);
            case STEEL_HIT -> sounds.play(SoundManager.Sound.STEEL_HIT);
            case BRICK_DESTROYED -> sounds.play(SoundManager.Sound.BRICK_DESTROYED);
        }
    }
}
