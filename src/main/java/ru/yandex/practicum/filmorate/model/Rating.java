package ru.yandex.practicum.filmorate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
    G — у фильма нет возрастных ограничений,
    PG — детям рекомендуется смотреть фильм с родителями,
    PG-13 — детям до 13 лет просмотр не желателен,
    R — лицам до 17 лет просматривать фильм можно только в присутствии взрослого,
    NC-17 — лицам до 18 лет просмотр запрещён.
     */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rating {

    Long id;
    String name;
}
