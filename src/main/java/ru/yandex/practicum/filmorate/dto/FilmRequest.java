package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.*;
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

    @Size(max = 200, message = "превышена максимальная длина описания фильма (200 символов) (фильм)")
    private String description;
    @NotNull(message = "не указана дата релиза (фильм)")
    @Past(message = "некорректная дата релиза")
    private LocalDate releaseDate;
    @NotNull(message = "не указана продолжительность фильма (фильм)")
    @Positive(message = "продолжительность фильма <= 0 (фильм)")
    private Integer duration;

    private Rating mpa;

    private Collection<Genre> genres;
}
