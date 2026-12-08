package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.Genre;

import java.util.Collection;
import java.util.Optional;

public interface GenreStorage {

    public Collection<Genre> findAll();

    public Optional<Genre> findById(long id);

    public Collection<Genre> findGenreFilm(long id);

    public void removeGenresFilm(long idFilm);

    public void addGenreFilm(long idFilm, long idGenre);
}
