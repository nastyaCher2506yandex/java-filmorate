package ru.yandex.practicum.filmorate.dto;

import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class LikeFilmsDto {

    private Long idFilm;
    private String nameFilm;
    private Set<LikedUserDto> like = new HashSet<>();
}
