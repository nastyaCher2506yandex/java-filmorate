package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.dto.LikeFilmsDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.storage.LikeFilmStorage;

import java.util.Optional;

@Component
public class LikeFilmDbStorage extends BaseRepository<LikeFilmsDto> implements LikeFilmStorage {

    public LikeFilmDbStorage(JdbcClient jdbcClient, RowMapper<LikeFilmsDto> mapper) {
        super(jdbcClient, mapper);
    }

    @Override
    public Optional<LikeFilmsDto> findLikedFilm(long id) {
        String query = "SELECT f.id AS film_id, " +
                "f.name AS film_name, " +
                "STRING_AGG(u.id, ', ') AS users_id, " +
                "STRING_AGG(u.name, ', ') AS users_name " +
                "FROM liked_film AS lf " +
                "LEFT JOIN films AS f ON lf.id_film = f.id " +
                "LEFT JOIN users AS u ON u.id = lf.id_user " +
                "WHERE f.id = ? " +
                "GROUP BY f.id, f.name " +
                "ORDER BY f.id";

        return findOne(query,id);
    }

    @Override
    public LikeFilmsDto addLike(long idUser, long idFilm) {
        String query = "INSERT INTO liked_film (id_user,id_film) " +
                "VALUES (?,?)";

        insert(query,idUser,idFilm);

        Optional<LikeFilmsDto> likeFilmsDto = findLikedFilm(idFilm);

        if (likeFilmsDto.isEmpty()) throw new NotFoundException("лайки не найдены");

        return likeFilmsDto.get();
    }

    @Override
    public void removeLike(long idUser, long idFilm) {
        String query = "DELETE FROM liked_film WHERE id_user = ? AND id_film = ?";

        delete(query,idUser,idFilm);
    }
}
