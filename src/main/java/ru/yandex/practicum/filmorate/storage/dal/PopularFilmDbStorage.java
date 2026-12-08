package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.dto.PopularFilmDto;
import ru.yandex.practicum.filmorate.storage.PopularFilmStorage;

import java.util.Collection;

@Repository
public class PopularFilmDbStorage extends BaseRepository<PopularFilmDto> implements PopularFilmStorage {

    public PopularFilmDbStorage(JdbcClient jdbcClient, RowMapper<PopularFilmDto> mapper) {
        super(jdbcClient, mapper);
    }

    @Override
    public Collection<PopularFilmDto> findPopularFilm(int size) {
        String query = "SELECT f.name AS film_name, f.id AS film_id, COUNT(lf.id_film) AS count_like " +
                "FROM liked_film AS lf " +
                "INNER JOIN films AS f ON f.id = lf.id_film " +
                "GROUP BY f.id, f.name " +
                "ORDER BY count_like DESC " +
                "LIMIT ?";

        return findMany(query,size);
    }
}
