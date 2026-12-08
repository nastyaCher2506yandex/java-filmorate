package ru.yandex.practicum.filmorate.dto;

import lombok.Data;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.time.LocalDate;
import java.util.Collection;

@Data
public class FilmResponse {

    private long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private Integer duration;

    private Rating mpa;
    private Collection<Genre> genres;
}
