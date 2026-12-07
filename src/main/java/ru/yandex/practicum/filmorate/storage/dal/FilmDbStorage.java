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
        String query = "SELECT * FROM films";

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
        String query = "SELECT * FROM films WHERE id = ?";

        return findOne(query,filmId);
    }
}
