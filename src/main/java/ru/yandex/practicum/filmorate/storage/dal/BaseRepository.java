package ru.yandex.practicum.filmorate.storage.dal;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import ru.yandex.practicum.filmorate.exception.InternalServerException;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class BaseRepository<T> {

    private final JdbcClient jdbcClient;
    private final RowMapper<T> mapper;

    protected Optional<T> findOne(String query, Object... params) {
        return jdbcClient.sql(query)
                .params(params)
                .query(mapper)
                .optional();
    }

    protected List<T> findMany(String query, Object... params) {
        return jdbcClient.sql(query)
                .params(params)
                .query(mapper)
                .list();
    }

    protected boolean deleteUser(long id, String query) {
        int rowsDeleted = jdbcClient.sql(query)
                .param(id)
                .update();
        return rowsDeleted > 0;
    }

    protected boolean delete(String query, Object... params) {
        int rowsDeleted = jdbcClient.sql(query)
                .params(params)
                .update();
        return rowsDeleted > 0;
    }

    protected long insert(String query, Object... params) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(query)
                .params(params)
                .update(keyHolder);

        Number id = keyHolder.getKey();
        if (id != null) {
            return id.longValue();
        } else {
            throw new InternalServerException("Не удалось сохранить данные");
        }
    }

    protected void insertWithoutID(String query, Object... params) {
        jdbcClient.sql(query)
                .params(params)
                .update();
    }

    protected void update(String query, Object... params) {
        int rowsUpdated = jdbcClient.sql(query)
                .params(params)
                .update();
        if (rowsUpdated == 0) {
            throw new InternalServerException("Не удалось обновить данные");
        }
    }
}
