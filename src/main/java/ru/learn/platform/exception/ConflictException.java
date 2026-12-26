package ru.learn.platform.exception;

/** Дубликат или запрещённое состоянием действие (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
