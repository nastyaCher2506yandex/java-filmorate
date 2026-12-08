package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.LikeFilmsDto;
import ru.yandex.practicum.filmorate.dto.LikedUserDto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

@Component
public class LikeFilmsMapper implements RowMapper<LikeFilmsDto> {

    @Override
    public LikeFilmsDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        LikeFilmsDto likeFilmsDto = new LikeFilmsDto();

        likeFilmsDto.setIdFilm(resultSet.getLong("film_id"));
        likeFilmsDto.setNameFilm(resultSet.getString("film_name"));

        String idUsersStr = resultSet.getString("users_id");
        String nameUsersStr = resultSet.getString("users_name");

        Set<LikedUserDto> users = new HashSet<>();

        if (! (idUsersStr == null || idUsersStr.isBlank()
                || nameUsersStr == null || nameUsersStr.isBlank())) {
            String[] idUsers = idUsersStr.split(", ");
            String[] nameUsers = nameUsersStr.split(", ");

            for (int i = 0; i < idUsers.length; i++) {
                users.add(new LikedUserDto(Long.parseLong(idUsers[i]),nameUsers[i]));
            }
        }

        likeFilmsDto.setLike(users);

        return likeFilmsDto;
    }
}
