package ru.yandex.practicum.filmorate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

@Data
public class UpdateUserRequest {

    @Email(message = "некорректный формат почты (пользователь)")
    private String email;

    @NotNull(message = "не указан id пользователя")
    private Long id;
    private String login;
    private String name;
    private LocalDate birthday;

    public boolean hasEmail() {
        return ! (email == null || email.isBlank());
    }

    public boolean hasLogin() {
        if (login == null || login.isBlank()) return false;

        if (login.contains(" ")) {
            throw new ValidationException("логин содержит пробелы");
        }

        return true;
    }

    public boolean hasName() {
        return ! (name == null || name.isBlank());
    }

    public boolean hasBirthday() {
        if (birthday == null) return false;

        if (birthday.isAfter(LocalDate.now())) {
            throw new ValidationException("день рождение указано в будующем");
        }

        return true;
    }
}