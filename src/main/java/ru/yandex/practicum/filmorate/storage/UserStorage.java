package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;
import java.util.Optional;

public interface UserStorage {

    //метод возвращает количество пользователей
    public int sizeUser();

    //метод возращает всех пользователей
    public Collection<User> findAll();

    //метод возращает пользователя по id
    public Optional<User> findByIdUser(long userId);

    //метод для добавления элемента
    public User addUser(User user);

    //метод обновления данных о пользователе\
    public User updateUser(User user);

    //метод для поиска пользователя по почте
    public Optional<User> findByEmail(String email);

    public Collection<User> findUserLikedFilm(long idFilm);
}
