package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.LikeFilmsDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;

import java.util.Optional;

@Component
public class LikeFilmDbStorage extends BaseRepository<LikeFilmsDto> {

    public LikeFilmDbStorage(JdbcClient jdbcClient, RowMapper<LikeFilmsDto> mapper) {
        super(jdbcClient, mapper);
    }

    public Optional<LikeFilmsDto> findLikedFilm(long id) {
        String query = "SELECT id FROM films WHERE id = ?";

        return findOne(query,id);
    }

    public LikeFilmsDto addLike(long idUser, long idFilm) {
        String query = "INSERT INTO liked_film (id_user,id_film) " +
                "VALUES (?,?)";

        insert(query,idUser,idFilm);

        Optional<LikeFilmsDto> likeFilmsDto = findLikedFilm(idFilm);

        if (likeFilmsDto.isEmpty()) throw new NotFoundException("лайки не найдены");

        return likeFilmsDto.get();
    }

    public LikeFilmsDto removeLike(long idUser, long idFilm) {
        String query = "DELETE FROM liked_film WHERE id_user = ? AND id_film = ?";

        delete(query,idUser,idFilm);

        Optional<LikeFilmsDto> likeFilmsDto = findLikedFilm(idFilm);

        if (likeFilmsDto.isEmpty()) throw new NotFoundException("лайки не найдены");

        return likeFilmsDto.get();
    }
}
