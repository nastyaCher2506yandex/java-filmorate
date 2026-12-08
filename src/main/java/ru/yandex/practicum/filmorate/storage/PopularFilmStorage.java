package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.dto.PopularFilmDto;

import java.util.Collection;

public interface PopularFilmStorage {

    public Collection<PopularFilmDto> findPopularFilm(int size);
}
