package ru.yandex.practicum.filmorate.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.*;

@Slf4j
@Component
public class InMemoryFilmStorage implements FilmStorage {

    //таблица данных всех фильмов
    private final Map<Long, Film> films = new HashMap<>();

    //получение списка всех фильмов
    @Override
    public Collection<Film> findAll() {
        return films.values();
    }

    //получение количества фильмов
    @Override
    public int sizeFilms() {
        return films.size();
    }

    @Override
    public Film addFilm(Film film) {
        film.setId(getNextId());
        films.put(film.getId(),film);

        return film;
    }

    @Override
    public Film updateFilm(Film film) {
        Film oldFilm = films.get(film.getId());

        //проверяем, какие данных хотят изменить и меняем их
        if (film.getName() != null && !film.getName().isBlank()) {
            oldFilm.setName(film.getName());
        }

        if (film.getDescription() != null && !film.getDescription().isBlank()) {
            oldFilm.setDescription(film.getDescription());
        }

        if (film.getReleaseDate() != null) {
            oldFilm.setReleaseDate(film.getReleaseDate());
        }

        if (film.getDuration() != null) {
            oldFilm.setDuration(film.getDuration());
        }

        return oldFilm;
    }

    @Override
    public Optional<Film> findByIdFilm(long filmId) {
        return Optional.ofNullable(films.get(filmId));
    }

    private long getNextId() {
        long currentMaxId = films.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}
