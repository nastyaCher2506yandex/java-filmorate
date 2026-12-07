package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.mapper.FilmMapper;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.FilmStorage;
import ru.yandex.practicum.filmorate.storage.UserStorage;
import ru.yandex.practicum.filmorate.storage.dal.GenreDbStorage;
import ru.yandex.practicum.filmorate.storage.dal.LikeFilmDbStorage;
import ru.yandex.practicum.filmorate.storage.dal.PopularFilmDbStorage;
import ru.yandex.practicum.filmorate.storage.dal.RatingDbStorage;

import java.time.LocalDate;
import java.util.*;


/*данный класс описывает бизнес-логику:
    1. Поставить лайк на фильм (1 пользователь - 1 лайк)
    2. Удаление лайка
    3. Вывод 10 фильмов наиболее популярных фильмов по количеству лайков
    4. Получение списка всех фильмов
    5. Создание фильма
    6. Обновление данных о фильме
 */

@Service
@Slf4j
public class FilmService {

    //хранилище данных о фильмах и основные действия с ними
    private final FilmStorage filmStorage;

    //хранилище данных о пользователях
    //используется для работы с лайками
    private final UserStorage userStorage;

    //хранилище жанров
    private final GenreDbStorage genreStorage;

    //хранилище рейтингов фильма
    private final RatingDbStorage ratingStorage;

    //хранилище популярных фильмов
    private final PopularFilmDbStorage popularFilmDbStorage;

    //хранилище лайков фильмов
    private final LikeFilmDbStorage likeFilmStorage;

    @Autowired
    public FilmService(@Qualifier("filmDbStorage") FilmStorage filmStorage, @Qualifier("userDbStorage") UserStorage userStorage,
                       GenreDbStorage genreStorage, RatingDbStorage ratingStorage, PopularFilmDbStorage popularFilmDbStorage, LikeFilmDbStorage likeFilmStorage) {
        this.userStorage = userStorage;
        this.filmStorage = filmStorage;
        this.genreStorage = genreStorage;
        this.ratingStorage = ratingStorage;
        this.popularFilmDbStorage = popularFilmDbStorage;
        this.likeFilmStorage = likeFilmStorage;
    }

    //получение списка всех фильмов
    public Collection<FilmResponse> findAll() {
        log.info("Получение всех фильмов.  Всего: {}", filmStorage.sizeFilms());
        return filmStorage.findAll().stream()
                .map(FilmMapper::mapToFilmResponse)
                .toList();
    }

    public FilmResponse findById(long id) {
        Optional<Film> film = filmStorage.findByIdFilm(id);

        if (film.isEmpty()) throw new NotFoundException("фильм c id = " + id + " не найден");

        log.info("Получен фильм с id = {}", id);
        return FilmMapper.mapToFilmResponse(film.get());
    }

    //добавление нового фильма
    public FilmResponse create(FilmRequest filmRequest) {

        if (filmRequest.getDescription() == null || filmRequest.getDescription().isBlank()) {
            filmRequest.setDescription("");
        }

        if (filmRequest.getDescription().length() > 200) {
            throw new ValidationException("превышена максимальная длина описания фильма (200 символов) (фильм)");
        }

        if (filmRequest.getReleaseDate().isBefore(LocalDate.of(1895,12,28))) {
            throw new ValidationException("дата релиза раньше 28 декабря 1895 года (фильм)");
        }

        if (filmRequest.getDuration() <= 0) {
            throw new ValidationException("продолжительность фильма <= 0 (фильм)");
        }

        Film film = FilmMapper.mapToFilm(filmRequest);

        film.setRating(findRating(film.getRating().getId()));
        film.setGenres(fillGenres(film.getGenres()));

        film = filmStorage.addFilm(film);
        addGenreFilm(film.getGenres(),film.getId());

        log.info("Создан фильм с id={}",film.getId());
        return FilmMapper.mapToFilmResponse(film);
    }

    public FilmResponse update(UpdateFilmRequest newFilm) {
        Film oldFilm = filmStorage.findByIdFilm(newFilm.getId())
                .map(film -> FilmMapper.updateFilmsFields(film,newFilm))
                .orElseThrow(() -> new NotFoundException("фильм с таким id не найден"));

        oldFilm = filmStorage.updateFilm(oldFilm);
        if (newFilm.hasGenres()) updateGenreFilm(oldFilm.getGenres(),oldFilm.getId());

        log.info("Обновление данные фильма с id={}",oldFilm.getId());
        return FilmMapper.mapToFilmResponse(oldFilm);
    }

    public void updateGenreFilm(Collection<Genre> newGenres, long idFilm) {
        genreStorage.removeGenresFilm(idFilm);

        addGenreFilm(newGenres,idFilm);
    }

    public void addGenreFilm(Collection<Genre> genres, long idFilm) {
        genres.forEach(genre -> genreStorage.addGenreFilm(idFilm,genre.getId()));
    }

    //добавление лайка
    public LikeFilmsDto addLike(long id, long idUser) {
        //получаем фильм и пользователя
        Optional<Film> film = filmStorage.findByIdFilm(id);
        Optional<User> user = userStorage.findByIdUser(idUser);

        //проверяем есть ли фильм и пользователь
        if (film.isEmpty()) {
            throw new NotFoundException("Фильм с id=" + id + " не найден");
        }

        if (user.isEmpty()) {
            throw new NotFoundException("Пользователь с id=" + idUser + " не найден");
        }

        log.info("Пользователь с id={} добавил лайк фильму с id={}", idUser, id);
        return likeFilmStorage.addLike(user.get().getId(),film.get().getId());
    }

    //удаление лайка
    public LikeFilmsDto removeLike(long id, long idUser) {
        //получаем фильм и пользователя
        Optional<Film> film = filmStorage.findByIdFilm(id);
        Optional<User> user = userStorage.findByIdUser(idUser);

        if (film.isEmpty()) {
            throw new NotFoundException("Фильм с id=" + id + " не найден");
        }

        if (user.isEmpty()) {
            throw new NotFoundException("Пользователь с id=" + idUser + " не найден");
        }

        log.info("Пользователь с id={} удалил лайк у фильма с id={}", idUser, id);

        return likeFilmStorage.removeLike(user.get().getId(), film.get().getId());
    }

    //вывод популярных фильмов (размер списка size)
    public Collection<PopularFilmDto> findPopularFilm(int size) {
        if (size <= 0) {
            throw new ValidationException("Размер должен быть больше нуля");
        }

        Collection<PopularFilmDto> result = popularFilmDbStorage.findPopularFilm(size);

        log.info("Было получено {} популярных фильмов по лайкам", result.size());
        return result;
    }

    public LikeFilmsDto findLikeFilm(long idFilm) {
        Optional<LikeFilmsDto> likeFilmsDto = likeFilmStorage.findLikedFilm(idFilm);

        if (likeFilmsDto.isEmpty()) throw new NotFoundException("данные не найдены");

        log.info("Поиск лайков на фильм прошел успешно");
        return likeFilmsDto.get();
    }

    public Collection<Rating> findAllRating() {
        log.info("Получены все данные о рейтингах");
        return ratingStorage.findAll();
    }

    public Rating findRating(long id) {
        Optional<Rating> rating = ratingStorage.findById(id);

        if (rating.isEmpty()) throw new NotFoundException("рейтинг не найден");

        log.info("Получены все данные о рейтинге с id = " + id);

        return rating.get();
    }

    public Collection<Genre> findAllGenre() {
        log.info("Получены все данные о жанрах");

        return genreStorage.findAll();
    }

    public Genre findGenre(long id) {
        Optional<Genre> genre = genreStorage.findById(id);

        if (genre.isEmpty()) throw new NotFoundException("рейтинг не найден");

        log.info("Получены все данные о жанре с id = " + id);

        return genre.get();
    }

    public Collection<Genre> fillGenres(Collection<Genre> genres) {
        if (genres == null || genres.isEmpty()) return new ArrayList<>();

        return new LinkedHashSet<>(genres).stream()
                .map(genre -> {
                    Optional<Genre> genreFilm = genreStorage.findById(genre.getId());

                    if (genreFilm.isEmpty()) throw new NotFoundException("рейтинг не найден");

                    return genreFilm.get();
                })
                .toList();
    }
}
