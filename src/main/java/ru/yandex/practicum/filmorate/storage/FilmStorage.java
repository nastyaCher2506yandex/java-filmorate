package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;
import java.util.Optional;

public interface FilmStorage {

    //метод выводит данные о всех фильмах
    public Collection<Film> findAll();

    //метод возращает количество фильмов
    public int sizeFilms();

    //метод обновляет данные о фильме
    public Film updateFilm(Film film);

    //метод добавления фильма
    public Film addFilm(Film film);

    //метод поиска по id
    public Optional<Film> findByIdFilm(long filmId);
}
