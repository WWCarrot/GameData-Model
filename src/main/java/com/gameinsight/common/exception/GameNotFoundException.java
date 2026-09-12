package com.gameinsight.common.exception;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String gameCode) {
        super("game not found: " + gameCode);
    }
}

