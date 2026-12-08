package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.dto.LikeFilmsDto;

import java.util.Optional;

public interface LikeFilmStorage {

    public Optional<LikeFilmsDto> findLikedFilm(long id);

    public LikeFilmsDto addLike(long idUser, long idFilm);

    public void removeLike(long idUser, long idFilm);
}
