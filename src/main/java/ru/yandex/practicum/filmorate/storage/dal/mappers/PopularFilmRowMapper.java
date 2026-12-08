package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.PopularFilmDto;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class PopularFilmRowMapper implements RowMapper<PopularFilmDto> {

    @Override
    public PopularFilmDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        PopularFilmDto popularFilmDto = new PopularFilmDto();
        popularFilmDto.setId(resultSet.getLong("film_id"));
        popularFilmDto.setNameFilm(resultSet.getString("film_name"));
        popularFilmDto.setCountLike(resultSet.getInt("count_like"));

        return popularFilmDto;
    }
}
