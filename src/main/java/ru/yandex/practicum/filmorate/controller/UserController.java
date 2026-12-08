package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.dto.UpdateUserRequest;
import ru.yandex.practicum.filmorate.dto.UserAddedDBDto;
import ru.yandex.practicum.filmorate.dto.UserRequest;
import ru.yandex.practicum.filmorate.dto.UserResponse;
import ru.yandex.practicum.filmorate.service.UserService;

import java.util.Collection;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Collection<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}/friends")
    public Collection<UserResponse> findFriends(@PathVariable long id) {
        return userService.findFriedsUser(id);
    }

    @GetMapping("/{id}/friends/common/{otherId}")
    public Collection<UserResponse> findCommonFriends(@PathVariable long id, @PathVariable long otherId) {
        return userService.findCommonFriends(id,otherId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAddedDBDto create(@Valid @RequestBody UserRequest userRequest) {
        return userService.create(userRequest);
    }

    @PutMapping
    public UserResponse update(@RequestBody UpdateUserRequest user) {
        return userService.update(user);
    }

    @PutMapping("/{id}/friends/{friendId}")
    public void addFriends(@PathVariable long id, @PathVariable long friendId) {
        userService.addFriends(id,friendId);
    }

    @DeleteMapping("/{id}/friends/{friendId}")
    public void removeFriends(@PathVariable long id, @PathVariable long friendId) {
        userService.removeFriends(id,friendId);
    }
}
