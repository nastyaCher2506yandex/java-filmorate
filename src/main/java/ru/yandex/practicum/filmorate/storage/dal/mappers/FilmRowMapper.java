package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.dal.GenreDbStorage;
import ru.yandex.practicum.filmorate.storage.dal.RatingDbStorage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;

@Component
public class FilmRowMapper implements RowMapper<Film> {

    private final GenreDbStorage genreDbStorage;
    private final RatingDbStorage ratingDbStorage;

    FilmRowMapper(GenreDbStorage genreDbStorage, RatingDbStorage ratingDbStorage) {
        this.genreDbStorage = genreDbStorage;
        this.ratingDbStorage = ratingDbStorage;
    }

    @Override
    public Film mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        Film film = new Film();
        film.setId(resultSet.getLong("id"));
        film.setName(resultSet.getString("name"));
        film.setDescription(resultSet.getString("description"));
        film.setReleaseDate(resultSet.getObject("release_date", LocalDate.class));
        film.setDuration(resultSet.getInt("duration"));

        film.setRating(ratingDbStorage.findById(resultSet.getLong("id_rating")).get());
        film.setGenres(new HashSet<>(genreDbStorage.findGenreFilm(film.getId())));

        return film;
    }
}
