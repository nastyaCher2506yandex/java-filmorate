package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.storage.GenreStorage;

import java.util.Collection;
import java.util.Optional;

@Repository
public class GenreDbStorage extends BaseRepository<Genre> implements GenreStorage {

    public GenreDbStorage(JdbcClient jdbcClient, RowMapper<Genre> mapper) {
        super(jdbcClient, mapper);
    }

    @Override
    public Collection<Genre> findAll() {
        String query = "SELECT * FROM genre";

        return findMany(query);
    }

    @Override
    public Optional<Genre> findById(long id) {
        String query = "SELECT * FROM genre WHERE id = ?";

        return findOne(query,id);
    }

    //метод вернет все жанры фильма
    @Override
    public Collection<Genre> findGenreFilm(long id) {
        String query = "SELECT * FROM genre " +
                "WHERE id IN (SELECT id_genre FROM genre_film WHERE id_film = ?)";

        return findMany(query,id);
    }

    @Override
    public void removeGenresFilm(long idFilm) {
        String query = "DELETE FROM genre_film WHERE id_film = ?";

        delete(query,idFilm);
    }

    @Override
    public void addGenreFilm(long idFilm, long idGenre) {
        String query = "INSERT INTO genre_film (id_genre,id_film) VALUES (?,?)";

        insertWithoutID(query,idGenre,idFilm);
    }
}
