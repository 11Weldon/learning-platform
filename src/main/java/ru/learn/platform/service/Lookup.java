package ru.learn.platform.service;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learn.platform.exception.NotFoundException;

/** Общий поиск по id с понятной ошибкой 404. */
final class Lookup {

    private Lookup() {
    }

    static <T> T require(JpaRepository<T, Long> repository, Long id, String what) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(what + " с id=" + id + " не найден(а)"));
    }
}
