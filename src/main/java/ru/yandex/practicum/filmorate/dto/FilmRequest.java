package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.time.LocalDate;
import java.util.Collection;

@Data
public class FilmRequest {

    @NotNull(message = "не указано название (фильм)")
    @NotBlank(message = "не указано название (фильм)")
    private String name;

    private String description;
    @NotNull(message = "не указана дата релиза (фильм)")
    private LocalDate releaseDate;
    @NotNull(message = "не указана продолжительность фильма (фильм)")
    private Integer duration;

    private Rating mpa;

    private Collection<Genre> genres;
}
