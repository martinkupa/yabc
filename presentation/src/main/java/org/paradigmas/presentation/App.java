package org.paradigmas.presentation;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.paradigmas.model.*;

import java.io.IOException;

public class App extends Application {
    private DocumentManager documentManager;

    @Override
    public void start(Stage stage) throws IOException {
        EventHandler<MouseEvent> goToMenu = event -> documentManager.switchDocument(MenuDocument.class);

        var gameDocument = new GameDocument(goToMenu);

        EventHandler<MouseEvent> goToGameSingle = event -> {
            try {
                gameDocument.setWorld(new GameWorld(1));
            } catch (LevelParsingException e) {
                throw new RuntimeException(e);
            }
            documentManager.switchDocument(GameDocument.class);
        };
        EventHandler<MouseEvent> goToGameTwo = event -> {
            try {
                gameDocument.setWorld(new GameWorld(2));
            } catch (LevelParsingException e) {
                throw new RuntimeException(e);
            }
            documentManager.switchDocument(GameDocument.class);
        };
        EventHandler<MouseEvent> exit = event -> documentManager.close();
        documentManager = new DocumentManager(stage, new MenuDocument(goToGameSingle, goToGameTwo, exit));
        documentManager.registerDocument(gameDocument);

        documentManager.show();
    }

    public static void main(String[] args) throws LevelParsingException {
        launch();
    }

}