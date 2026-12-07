package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.*;
import ru.yandex.practicum.filmorate.service.FilmService;

import java.util.Collection;

@RestController
@RequestMapping("/films")
public class FilmController {

    private final FilmService filmService;

    @Autowired
    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    @GetMapping
    public Collection<FilmResponse> findAll() {
        return filmService.findAll();
    }

    @GetMapping("/{id}")
    public FilmResponse findByIdFim(@PathVariable long id) {
        return filmService.findById(id);
    }

    @GetMapping("/popular")
    public Collection<PopularFilmDto> findPopularFilm(@RequestParam(defaultValue = "10") int count) {
        return filmService.findPopularFilm(count);
    }

    @GetMapping("/{id}/like")
    public LikeFilmsDto findLikeFilm(@PathVariable long id) {
        return filmService.findLikeFilm(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmResponse create(@Valid @RequestBody FilmRequest film) {
        return filmService.create(film);
    }

    @PutMapping
    public FilmResponse update(@RequestBody UpdateFilmRequest film) {
        return filmService.update(film);
    }

    @PutMapping("/{id}/like/{userId}")
    public LikeFilmsDto addLike(@PathVariable long id, @PathVariable long userId) {
        return filmService.addLike(id,userId);
    }

    @DeleteMapping("/{id}/like/{userId}")
    public LikeFilmsDto removeLike(@PathVariable long id, @PathVariable long userId) {
        return filmService.removeLike(id,userId);
    }
}
