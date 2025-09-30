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
        EventHandler<MouseEvent> goToGameSingle = event -> {
            GameDocument newGame = new GameDocument(goToMenu, 1);
            documentManager.registerDocument(newGame);
            documentManager.switchDocument(GameDocument.class);
        };
        EventHandler<MouseEvent> goToGameTwo = event -> {
            GameDocument newGame = new GameDocument(goToMenu, 2);
            documentManager.registerDocument(newGame);
            documentManager.switchDocument(GameDocument.class);
        };
        EventHandler<MouseEvent> exit = event -> documentManager.close();
        documentManager = new DocumentManager(stage, new MenuDocument(goToGameSingle, goToGameTwo, exit));
        documentManager.show();
    }

    public static void main(String[] args) throws LevelParsingException {
        launch();
    }

}