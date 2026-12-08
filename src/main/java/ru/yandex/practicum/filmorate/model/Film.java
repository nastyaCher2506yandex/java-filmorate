package ru.yandex.practicum.filmorate.model;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

/**
 * Film.
 */
@Data
@RequiredArgsConstructor
public class Film {

    private Long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private Integer duration;

    private Rating rating;
    private Collection<Genre> genres;

    private Set<User> like;
}
