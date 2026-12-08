package ru.yandex.practicum.filmorate.model;

import jakarta.validation.constraints.Email;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

// добавим проверку на пустые объекты
// Spring автоматически залогирует некоректные данные
@Data
@EqualsAndHashCode(of = { "email" })
@RequiredArgsConstructor
public class User {

    private Long id;

    @Email(message = "некорректный формат почты")
    private String email;
    private String login;
    private String name;
    private LocalDate birthday;
}
