package ru.learn.platform.exception;

/** Роль или связь пользователя не позволяет действие (HTTP 403). */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
