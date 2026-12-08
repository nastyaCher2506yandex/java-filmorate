package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

//Класс с необходимыми полями для запросов
@Data
public class UserRequest {

    @Email(message = "некорректный формат почты (пользователь)")
    @NotBlank(message = "не указана почта (пользователь)")
    @NotNull(message = "не указана почта (пользователь)")
    private String email;

    @NotNull(message = "не указан логин (пользователь)")
    @NotBlank(message = "не указан логин (пользователь)")
    @Pattern(regexp = "^\\S+$", message = "Текст не должен содержать пробельные символы")
    private String login;
    private String name;

    @PastOrPresent(message = "день рождение не может быть в будующем (пользователь)")
    @NotNull(message = "не указана дата рождения (пользователь)")
    private LocalDate birthday;
}
