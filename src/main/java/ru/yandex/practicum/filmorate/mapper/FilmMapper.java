package ru.yandex.practicum.filmorate.mapper;

import ru.yandex.practicum.filmorate.dto.*;
import ru.yandex.practicum.filmorate.model.Film;

public class FilmMapper {

    //преобразуем фильм для ответа
    public static FilmResponse mapToFilmResponse(Film film) {
        FilmResponse filmResponse = new FilmResponse();

        filmResponse.setId(film.getId());
        filmResponse.setName(film.getName());
        filmResponse.setDescription(film.getDescription());
        filmResponse.setReleaseDate(film.getReleaseDate());
        filmResponse.setDuration(film.getDuration());

        filmResponse.setMpa(film.getRating());
        filmResponse.setGenres(film.getGenres());

        return filmResponse;
    }

    //преобразуем входные данные на обновление в фильм
    public static Film updateFilmsFields(Film film, UpdateFilmRequest filmRequest) {
        if (filmRequest.hasName()) {
            film.setName(filmRequest.getName());
        }

        if (filmRequest.hasDescription()) {
            film.setDescription(filmRequest.getDescription());
        }

        if (filmRequest.hasReleaseDate()) {
            film.setReleaseDate(filmRequest.getReleaseDate());
        }

        if (filmRequest.hasDuration()) {
            film.setDuration(filmRequest.getDuration());
        }

        if (filmRequest.hasRating()) {
            film.setRating(filmRequest.getMpa());
        }

        if (filmRequest.hasGenres()) {
            film.setGenres(film.getGenres());
        }

        return film;
    }

    //преобразуем входные данные запроса в фильм
    public static Film mapToFilm(FilmRequest filmRequest) {
        Film film = new Film();

        film.setName(filmRequest.getName());
        film.setDescription(filmRequest.getDescription());
        film.setReleaseDate(filmRequest.getReleaseDate());
        film.setDuration(filmRequest.getDuration());

        film.setRating(filmRequest.getMpa());

        film.setGenres(filmRequest.getGenres());

        return film;
    }
}
