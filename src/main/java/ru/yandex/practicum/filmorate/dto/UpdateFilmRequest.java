package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Rating;

import java.time.LocalDate;
import java.util.Collection;

@Data
public class UpdateFilmRequest {

    @NotNull(message = "не указан id фильма")
    private Long id;
    private String name;
    private String description;
    private LocalDate releaseDate;
    private Integer duration;
    private Rating mpa;
    private Collection<Genre> genres;

    public boolean hasName() {
        return ! (name == null || name.isBlank());
    }

    public boolean hasDescription() {
        if (description == null || description.isBlank()) return false;

        if (description.length() > 200) {
            throw new ValidationException(
                    "превышена максимальная длина описания фильма (200 символов) (фильм)"
            );
        }

        return true;
    }

    public boolean hasReleaseDate() {
        if (releaseDate == null) return false;

        if (releaseDate.isBefore(LocalDate.of(1895, 12, 28))) {
            throw new ValidationException("фильм раньше 28 декабря 1895 года");
        }

        return true;
    }

    public boolean hasDuration() {
        if (duration == null) return false;

        if (duration <= 0) {
            throw new ValidationException("продолжительность фильма <= 0");
        }

        return true;
    }

    public boolean hasRating() {
        return ! (mpa == null);
    }

    public boolean hasGenres() {
        return ! (genres == null || genres.isEmpty());
    }
}
