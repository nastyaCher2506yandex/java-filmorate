package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    private String login;
    private String name;

    @NotNull(message = "не указана дата рождения (пользователь)")
    private LocalDate birthday;
}
