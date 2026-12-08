package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.FilmStorage;

import java.util.Collection;
import java.util.Optional;

@Repository
public class FilmDbStorage extends BaseRepository<Film> implements FilmStorage {

    public FilmDbStorage(JdbcClient jdbcClient, RowMapper<Film> mapper) {
        super(jdbcClient, mapper);
    }

    @Override
    public Collection<Film> findAll() {
        String query = "SELECT f.id AS film_id, " +
                "f.name AS film_name, " +
                "f.description AS description, " +
                "f.release_date AS release_date, " +
                "f.duration AS duration, " +
                "f.id_rating AS id_rating, " +
                "r.name AS name_rating, " +
                "STRING_AGG(g.id, ', ') AS genres_id, " +
                "STRING_AGG(g.name, ', ') AS genres_name " +
                "FROM films AS f " +
                "LEFT JOIN genre_film AS gf ON gf.id_film = f.id " +
                "LEFT JOIN genre AS g ON g.id = gf.id_genre " +
                "LEFT JOIN rating AS r ON r.id = f.id_rating " +
                "GROUP BY f.id, f.name, f.id, f.name,f.description,f.release_date,f.duration,f.id_rating,r.name " +
                "ORDER BY f.id";

        return findMany(query);
    }

    @Override
    public int sizeFilms() {
        return findAll().size();
    }

    @Override
    public Film updateFilm(Film film) {
        String query = "UPDATE films SET name = ?, description = ?, release_date = ?," +
                "duration = ?, id_rating = ? WHERE id = ?";

        update(query,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getRating().getId(),
                film.getId()
                );
        return film;
    }

    @Override
    public Film addFilm(Film film) {
        String query = "INSERT INTO films (name,description,release_date,duration,id_rating)" +
                "VALUES (?,?,?,?,?)";

        long id = insert(query,
                film.getName(),
                film.getDescription(),
                film.getReleaseDate(),
                film.getDuration(),
                film.getRating().getId());

        film.setId(id);

        return film;
    }

    @Override
    public Optional<Film> findByIdFilm(long filmId) {
        String query = "SELECT f.id AS film_id, " +
                "f.name AS film_name, " +
                "f.description AS description, " +
                "f.release_date AS release_date, " +
                "f.duration AS duration, " +
                "f.id_rating AS id_rating, " +
                "r.name AS name_rating, " +
                "STRING_AGG(g.id, ', ') AS genres_id, " +
                "STRING_AGG(g.name, ', ') AS genres_name " +
                "FROM films AS f " +
                "LEFT JOIN rating AS r ON r.id = f.id_rating " +
                "LEFT JOIN genre_film AS gf ON gf.id_film = f.id " +
                "LEFT JOIN genre AS g ON g.id = gf.id_genre " +
                "WHERE f.id = ? " +
                "GROUP BY f.id, f.name, f.id, f.name,f.description,f.release_date,f.duration,f.id_rating,r.name " +
                "ORDER BY f.id";

        return findOne(query,filmId);
    }
}
