package org.presentation;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    private DocumentManager documentManager;

    @Override
    public void start(Stage stage) throws IOException {
        EventHandler<MouseEvent> goToGame = event -> documentManager.switchDocument(GameDocument.class);
        EventHandler<MouseEvent> goToMenu = event -> documentManager.switchDocument(MenuDocument.class);
        EventHandler<MouseEvent> exit = event -> documentManager.close();
        documentManager = new DocumentManager(stage, new MenuDocument(goToGame, exit));
        documentManager.registerDocument(new GameDocument(goToMenu));
        documentManager.show();
    }

    public static void main(String[] args) {
        launch();
    }

}