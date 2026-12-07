package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.LikeFilmsDto;
import ru.yandex.practicum.filmorate.dto.LikedUserDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.mapper.UserMapper;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.FilmStorage;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;

@Component
public class LikeFilmsMapper implements RowMapper<LikeFilmsDto> {

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    public LikeFilmsMapper(@Qualifier("filmDbStorage") FilmStorage filmStorage, @Qualifier("userDbStorage") UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
    }

    @Override
    public LikeFilmsDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        LikeFilmsDto likeFilmsDto = new LikeFilmsDto();

        likeFilmsDto.setIdFilm(resultSet.getLong("id"));

        Collection<LikedUserDto> userLikedList = userStorage.findUserLikedFilm(likeFilmsDto.getIdFilm()).stream()
                        .map(UserMapper::mapToUserLikedDto)
                        .toList();


        likeFilmsDto.setLike(new HashSet<>(userLikedList));

        Optional<Film> film = filmStorage.findByIdFilm(likeFilmsDto.getIdFilm());
        if (film.isEmpty()) throw new NotFoundException("фильм не найден");

        likeFilmsDto.setNameFilm(film.get().getName());



        return likeFilmsDto;
    }
}
