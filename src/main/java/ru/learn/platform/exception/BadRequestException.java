package ru.learn.platform.exception;

/** Нарушено бизнес-правило во входных данных (HTTP 400). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
