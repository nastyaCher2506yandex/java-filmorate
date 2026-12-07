package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Rating;

import java.util.Collection;
import java.util.Optional;

@Repository
public class RatingDbStorage extends BaseRepository<Rating> {

    public RatingDbStorage(JdbcClient jdbcClient, RowMapper<Rating> mapper) {
        super(jdbcClient, mapper);
    }

    public Collection<Rating> findAll() {
        String query = "SELECT * FROM rating ORDER BY id";

        return findMany(query);
    }

    public Optional<Rating> findById(long id) {
        String query = "SELECT * FROM rating WHERE id = ?";

         return findOne(query,id);
    }
}
