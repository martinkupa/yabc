package org.paradigmas.presentation;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;
import org.paradigmas.model.GameWorld;
import org.paradigmas.model.LevelParsingException;

import java.io.IOException;

public class App extends Application {
    private DocumentManager documentManager;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        EventHandler<MouseEvent> goToMenu = event -> documentManager.switchDocument(MenuDocument.class);

        GameDocument gameDocument = null;
        try {
            gameDocument = new GameDocument(goToMenu);
        } catch (IOException e) {
            throw new Error(e);
        }

        var goToGameSingle = constructGoToGameLambda(gameDocument, 1);
        var goToGameTwo = constructGoToGameLambda(gameDocument, 2);

        EventHandler<MouseEvent> exit = event -> documentManager.close();
        MenuDocument menuDocument = null;
        try {
            menuDocument = new MenuDocument(goToGameSingle, goToGameTwo, exit);
        } catch (IOException e) {
            throw new Error(e);
        }

        documentManager = new DocumentManager(stage, menuDocument);
        documentManager.registerDocument(gameDocument);
        documentManager.show();
    }

    private EventHandler<MouseEvent> constructGoToGameLambda(@NotNull GameDocument gameDocument, int players) {
        return event -> {
            try {
                gameDocument.setWorld(new GameWorld(players));
            } catch (LevelParsingException e) {
                throw new Error(e);
            }
            documentManager.switchDocument(GameDocument.class);
        };
    }

}