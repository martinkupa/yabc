package org.paradigmas.model;

public class LevelParsingException extends Exception{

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
