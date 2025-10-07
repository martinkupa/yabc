package org.paradigmas.presentation;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Manages the lifecycle of {@link CustomFXMLDocument}s in a {@link Stage}.
 * Allows for registering multiple documents and switching between them.
 * Registered documents will be notified when they come in and out of view.
 */
@NotNullByDefault
public class DocumentManager {
    private final Scene scene;
    private final Map<Class<? extends CustomFXMLDocument>, CustomFXMLDocument> documents;

    /**
     * Constructs a {@link DocumentManager} for the specified {@link Stage}.
     * Note that there is no need to call {@link DocumentManager#registerDocument(CustomFXMLDocument)} on {@code initialDocument} as it is registered automatically.
     *
     * @param stage           The {@link Stage} on which to display the documents.
     * @param initialDocument The document that will be displayed.
     *
     */
    public DocumentManager(Stage stage, CustomFXMLDocument initialDocument) {
        documents = new HashMap<>();
        this.scene = new Scene(initialDocument, 0, 0);
        registerDocument(initialDocument);
        stage.setScene(scene);
    }

    /**
     * Registers a new {@code document} to the {@link DocumentManager}.
     * Only one instance of a given {@link CustomFXMLDocument} implementation may be registered at a time.
     * If a previous document of the same type as the one provided is registered, it is overwritten.
     *
     * @param document The document to be registered.
     */
    public <T extends CustomFXMLDocument> void registerDocument(@NotNull T document) {
        var previousDocument = documents.get(document.getClass());
        var currentDocument = (CustomFXMLDocument) scene.getRoot();
        documents.put(document.getClass(), document);
        if (previousDocument != null && currentDocument == previousDocument)
            switchDocument(document.getClass());
    }

    /**
     * Displays the current document.
     */
    public void show() {
        Stage stage = (Stage) scene.getWindow();
        CustomFXMLDocument currentDocument = (CustomFXMLDocument) scene.getRoot();
        currentDocument.shown(scene);
        stage.show();
    }

    /**
     * Closes the stage.
     */
    public void close() {
        Stage stage = (Stage) scene.getWindow();
        CustomFXMLDocument currentDocument = (CustomFXMLDocument) scene.getRoot();
        stage.close();
        currentDocument.hiddden(scene);
    }

    /**
     * Swaps the current document for a previously registered document of the specified {@code documentClass}.
     *
     * @see DocumentManager#registerDocument(CustomFXMLDocument)
     */
    public <T extends CustomFXMLDocument> void switchDocument(Class<T> documentClass) {
        CustomFXMLDocument newDocument = documents.get(documentClass);

        if (newDocument == null)
            throw new NoSuchElementException("Cannot switch to unregistered document " + documentClass.getName());

        CustomFXMLDocument oldDocument = (CustomFXMLDocument) scene.getRoot();
        newDocument.shown(scene);
        scene.setRoot(newDocument);
        oldDocument.hiddden(scene);
    }
}
