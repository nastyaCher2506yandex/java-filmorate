package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;

@Component
public class FilmRowMapper implements RowMapper<Film> {

    @Override
    public Film mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        Film film = new Film();
        film.setId(resultSet.getLong("film_id"));
        film.setName(resultSet.getString("film_name"));
        film.setDescription(resultSet.getString("description"));
        film.setReleaseDate(resultSet.getObject("release_date", LocalDate.class));
        film.setDuration(resultSet.getInt("duration"));

        long idRating = resultSet.getLong("id_rating");
        String nameRating = resultSet.getString("name_rating");

        film.setRating(new Rating(idRating,nameRating));

        String idGenresStr = resultSet.getString("genres_id");
        String nameGenresStr = resultSet.getString("genres_name");

        Collection<Genre> genres = new ArrayList<>();

        if (!(idGenresStr == null || idGenresStr.isBlank()
                || nameGenresStr == null || nameGenresStr.isBlank())) {
            String[] idGenres = resultSet.getString("genres_id").split(", ");
            String[] nameGenres = resultSet.getString("genres_name").split(", ");



            for (int i = 0; i < idGenres.length; i++) {
                genres.add(new Genre(Long.parseLong(idGenres[i]), nameGenres[i]));
            }
        }

        film.setGenres(genres);

        return film;
    }
}
