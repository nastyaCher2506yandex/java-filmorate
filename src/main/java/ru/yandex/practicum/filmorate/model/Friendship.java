package ru.yandex.practicum.filmorate.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Friendship {

    @NotNull(message = "не указан id пользователя")
    private User user1;
    @NotNull(message = "не указан id пользователя, которого хотят добавить в друзья")
    private User user2;

    private Boolean statusFriendship;
}
