package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.UpdateUserRequest;
import ru.yandex.practicum.filmorate.dto.UserAddedDBDto;
import ru.yandex.practicum.filmorate.dto.UserRequest;
import ru.yandex.practicum.filmorate.dto.UserResponse;
import ru.yandex.practicum.filmorate.exception.DuplicatedDataException;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.mapper.UserMapper;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;
import ru.yandex.practicum.filmorate.storage.dal.FriendshipDbStorage;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

/*данный класс описывает бизнес-логику:
    1. Добавление пользователя в друзья (добавление у одного, добавляется другому)
        Изменение ФП12. дружба работает в одностороннем порядке
    2. Удаление пользователя из друзей
    3. Вывод списка общих друзей
    4. Добавить пользователя
    5. Посмотреть всех пользователей
    6. Обновить данные о пользователе
 */

@Service
@Slf4j
public class UserService {

    //хранилище данных о пользователях и основая работа с ним
    private final UserStorage userStorage;

    //хранилище данных о дружбе пользователей и основная работа с ним
    private final FriendshipDbStorage friendshipStorage;

    public UserService(@Qualifier("userDbStorage") UserStorage userStorage, FriendshipDbStorage friendshipStorage) {
        this.userStorage = userStorage;
        this.friendshipStorage = friendshipStorage;
    }

    //получаем список все пользователей
    public Collection<UserResponse> findAll() {
        log.info("Получение всех пользователей.  Всего: {}", userStorage.sizeUser());
        return userStorage.findAll().stream()
                .map(UserMapper::mapToUserResponse)
                .toList();
    }

    //создаем нового пользователя
    public UserAddedDBDto create(UserRequest userRequest) {

        //проверяем, чтобы не было повторяющих email
        Optional<User> alreadyExistUser = userStorage.findByEmail(userRequest.getEmail());
        if (alreadyExistUser.isPresent()) {
            throw new DuplicatedDataException("данный имейл уже используется (пользователь)");
        }

        //проверяем, чтобы логин не содержал пробелом
        if (userRequest.getLogin().contains(" ")) {
            throw new ValidationException("логин не может содержать пробел (пользователь)");
        }

        //проверяем, что день рождение не в будующем
        if (userRequest.getBirthday().isAfter(LocalDate.now())) {
            throw new ValidationException("день рождение не может быть в будующем (пользователь)");
        }

        User user = UserMapper.mapToUser(userRequest);

        user = userStorage.addUser(user);

        log.info("Создан пользовать с id = {}",user.getId());
        return UserMapper.mapToCreatedUser(user);
    }

    //обновляем пользователя
    public UserResponse update(UpdateUserRequest newUser) {
        if (newUser.hasEmail()) {
            Optional<User> alreadyExistUser = userStorage.findByEmail(newUser.getEmail());
            if (alreadyExistUser.isPresent()) throw new DuplicatedDataException("Данный имейл уже используется");
        }

        User oldUser = userStorage.findByIdUser(newUser.getId())
                .map(user -> UserMapper.updateUserFields(user, newUser))
                .orElseThrow(() -> new NotFoundException("Пользователь с таким id не найден"));
        oldUser = userStorage.updateUser(oldUser);

        log.info("Обновлен пользовать с id = {}",oldUser.getId());

        return UserMapper.mapToUserResponse(oldUser);
    }

    //метод добавляет пользователя в друзья
    public void addFriends(long id, long idFriends) {
        //проверяем, что не указаны два одинаковый id
        if (id == idFriends) {
            log.warn("Отклонён запрос на добавления в друзья: указан один id");
            throw new DuplicatedDataException("указано два одинаковых id");
        }

        //добавляем пользователей в друзья
        log.info("Пользователь с id={} добавлен в друзья пользователю с id={}",id,idFriends);
        friendshipStorage.addFriend(id, idFriends);
    }

    //метод удаляет пользователя из друзей
    public void removeFriends(long id, long idFriends) {
        //проверяем, что не указаны два одинаковый id
        if (id == idFriends) {
            throw new DuplicatedDataException("Указаны для одинаковы id");
        }

        //удаляем из друзей
        friendshipStorage.removeFriend(id,idFriends);

        log.info("Пользователь с id={} удален из друзьей пользователя с id={}",id,idFriends);
    }

    //метод выводит список друзей пользователя
    public Collection<UserResponse> findFriedsUser(long id) {
        log.info("Вывод друзей пользователя");
        Optional<User> user = userStorage.findByIdUser(id);

        if (user.isEmpty()) {
            throw new NotFoundException("пользователь не на найден");
        }

        log.info("Получение списка друзей пользоватедя с id = {}",id);

        return friendshipStorage.findListFriendsUser(id).stream()
                .map(UserMapper::mapToUserResponse)
                .toList();
    }

    //метод выводит общих друзей пользователя
    public Collection<UserResponse> findCommonFriends(long id, long idOther) {
        //проверяем, что не указаны два одинаковый id
        if (id == idOther) {
            throw new DuplicatedDataException("Указаны для одинаковы id");
        }

        log.info("Вывод общих друзей с пользователем id = {} и пользователем id = {}",id,idOther);
        return friendshipStorage.findCommonFriends(id, idOther).stream()
                .map(UserMapper::mapToUserResponse)
                .toList();
    }
}
