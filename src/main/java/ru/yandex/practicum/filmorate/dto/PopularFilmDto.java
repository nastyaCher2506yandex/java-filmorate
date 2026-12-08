package ru.yandex.practicum.filmorate.dto;

import lombok.Data;

@Data
public class PopularFilmDto {

    Long id;
    String nameFilm;
    Integer countLike;
}
