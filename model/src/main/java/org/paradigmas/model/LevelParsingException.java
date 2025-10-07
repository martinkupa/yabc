package org.paradigmas.model;

/**
 * Specific exception used for errors during level parsing/creation.
 *
 * <p>Used to encapsulate any {@link Exception} thrown while reading resources,
 * parsing XML, or instantiating classes via reflection.</p>
 */
public class LevelParsingException extends Exception {

    public LevelParsingException() {
        super();
    }

    public LevelParsingException(String message) {
        super(message);
    }

    public LevelParsingException(String message, Throwable cause) {
        super(message, cause);
    }

    public LevelParsingException(Throwable cause) {
        super(cause);
    }
}
