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
import org.paradigmas.model.*;

import java.util.*;

public class GameDocument extends CustomFXMLDocument {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 640;

    private GameWorld gameWorld;
    private GameRenderer gameRenderer;
    private final List<PlayerTank> players;
    private final int numPlayers;
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    /** In ms/frame */
    private static final double FRAME_RATE = 1000/60f;
    private long lastUpdate;
    private final Timeline timeline;
    @FXML private Button menuButton;

    private final SoundManager sounds;
    private int indexLevel;
    private final static String[] levels = {"Lake.xml","Forest.xml","Maze.xml"};


    private StackPane finalScreen;
    private Label finalScreenLabel;
    private Button finalScreenButton;
    private final EventHandler<MouseEvent> handleMenuButtonClick;

    public GameDocument(EventHandler<MouseEvent> handleMenuButtonClick, int numPlayers) {
        this.handleMenuButtonClick = handleMenuButtonClick;
        this.numPlayers = Math.max(1, Math.min(2, numPlayers));
        this.timeline = new Timeline(new KeyFrame(Duration.millis(FRAME_RATE), e -> renderGame()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        loadFromFXML("game");

        this.menuButton.setOnMouseClicked(handleMenuButtonClick);

        this.players = new ArrayList<>();
        this.indexLevel = 0;
        this.lastUpdate = System.nanoTime();
        this.sounds = new SoundManager();
        startGame();
        this.gameRenderer = new GameRenderer(players.toArray(new PlayerTank[0]));
        createFinalScreen();
    }


    @Override
    public void shown(Scene scene) {
        scene.setFill(Color.BLACK);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> pressedKeys.add(e.getCode()));
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> pressedKeys.remove(e.getCode()));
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
        pressedKeys.clear();
    }

    private void updatePlayerInputs() {
        if (players.isEmpty()) return;

        // Jugador 1 (WASD)
        PlayerTank p1 = players.getFirst();
        if(pressedKeys.contains(KeyCode.SPACE))
            gameWorld.submitPlayerAction(p1, PlayerAction.SHOOT);
        if (pressedKeys.contains(KeyCode.W))
            gameWorld.submitPlayerAction(p1, PlayerAction.GO_UP);
        if (pressedKeys.contains(KeyCode.S))
            gameWorld.submitPlayerAction(p1, PlayerAction.GO_DOWN);
        if (pressedKeys.contains(KeyCode.A))
            gameWorld.submitPlayerAction(p1, PlayerAction.GO_LEFT);
        if (pressedKeys.contains(KeyCode.D))
            gameWorld.submitPlayerAction(p1, PlayerAction.GO_RIGHT);

        // Jugador 2 (flechas)
        if (players.size() > 1) {
            PlayerTank p2 = players.getLast();
            if(pressedKeys.contains(KeyCode.ENTER))
                gameWorld.submitPlayerAction(p2, PlayerAction.SHOOT);
            if (pressedKeys.contains(KeyCode.UP))
                gameWorld.submitPlayerAction(p2, PlayerAction.GO_UP);
            if (pressedKeys.contains(KeyCode.DOWN))
                gameWorld.submitPlayerAction(p2, PlayerAction.GO_DOWN);
            if (pressedKeys.contains(KeyCode.LEFT))
                gameWorld.submitPlayerAction(p2, PlayerAction.GO_LEFT);
            if (pressedKeys.contains(KeyCode.RIGHT))
                gameWorld.submitPlayerAction(p2, PlayerAction.GO_RIGHT);
        }
    }

    private void renderGame() {
        updatePlayerInputs();

        long now = System.nanoTime();
        if (lastUpdate > 0) {
            double deltaTime = (now - lastUpdate) /1_000_000_000.0;
            gameWorld.advance(deltaTime);
        }
        lastUpdate = now;

        // revisar estados de juego
        if (this.gameWorld.isWin()) {
            timeline.stop();
            showFinalScreen("VICTORIA"); // true -> botón vuelve al menú
            return;
        }

        if (this.gameWorld.isLevelCleared()) {
            this.gameWorld.notifyLevelCleared();
            this.indexLevel++;
            if (indexLevel < levels.length) {
                loadLevel(indexLevel);
            } else {
                timeline.stop();
                showFinalScreen("VICTORY");
                return;
            }
        }

        if (this.gameWorld.isDefeat()) {
            System.out.println("perdiste");
            timeline.stop();
            showFinalScreen("GAME OVER");
            return;
        }

        this.getChildren().clear();
        gameRenderer.render(this, gameWorld.getEntities());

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

    // carga el siguiente nivel
    private void loadLevel(int levelIndex) {
        this.gameWorld.reset();
        this.players.clear();
        try {
            for (var e : LevelParser.parseLevel(levels[levelIndex])) {
                if (e instanceof PlayerTank p) {
                    if (players.size() < numPlayers) {
                        players.add(p);
                        gameWorld.registerEntity(e);
                    }
                } else {
                    gameWorld.registerEntity(e);
                }
            }
        } catch (Exception e) {
            throw new Error(e);
        }
        this.gameRenderer = new GameRenderer(players.toArray(new PlayerTank[2]));
        this.lastUpdate = System.nanoTime();
        this.timeline.playFromStart();
    }

    private void startGame(){
        this.gameWorld = new GameWorld();
        try {
            for (var e : LevelParser.parseLevel(levels[indexLevel])) {
                if (e instanceof PlayerTank p) {
                    if (players.size() < numPlayers) {
                        players.add(p);
                        gameWorld.registerEntity(e);
                    }
                } else {
                    gameWorld.registerEntity(e);
                }
            }
        } catch (Exception e) {
            throw new Error(e);
        }

        this.gameWorld.addGameEventListener(event -> {
            switch (event) {
                case SHOOT -> sounds.play(SoundManager.Sound.SHOOT);
//                case TANK_DESTROYED -> sounds.play(SoundManager.Sound.TANK_DESTROYED);
//                case BASE_DESTROYED -> sounds.play(SoundManager.Sound.BASE_DESTROYED);
//                case ARMOR_HIT -> sounds.play(SoundManager.Sound.ARMOR_HIT);
//                case STEEL_HIT -> sounds.play(SoundManager.Sound.STEEL_HIT);
//                case BRICK_DESTROYED -> sounds.play(SoundManager.Sound.BRICK_DESTROYED);
            }
        });
    }

}
