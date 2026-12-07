package ru.yandex.practicum.filmorate.mapper;

import ru.yandex.practicum.filmorate.dto.*;
import ru.yandex.practicum.filmorate.model.User;

public class UserMapper {

    //преобразуем пользователя для ответа
    public static User mapToUser(UserRequest userRequest) {
        User user = new User();
        user.setLogin(userRequest.getLogin());
        user.setName(userRequest.getName());
        user.setEmail(userRequest.getEmail());
        user.setBirthday(userRequest.getBirthday());

        return user;
    }

    //преобразуем входные данные на обновление в пользователя
    public static UserResponse mapToUserResponse(User user) {
        UserResponse userResponse = new UserResponse();

        userResponse.setId(user.getId());
        userResponse.setName(user.getName());
        userResponse.setBirthday(user.getBirthday());
        userResponse.setLogin(user.getLogin());
        userResponse.setEmail(user.getEmail());

        return userResponse;
    }

    //преобразуем входные данные запроса в пользователя
    public static User updateUserFields(User user, UpdateUserRequest userRequest) {
        if (userRequest.hasEmail()) {
            user.setEmail(userRequest.getEmail());
        }

        if (userRequest.hasLogin()) {
            user.setLogin(userRequest.getLogin());
        }

        if (userRequest.hasName()) {
            user.setName(userRequest.getName());
        }

        if (userRequest.hasBirthday()) {
            user.setBirthday(userRequest.getBirthday());
        }

        return user;
    }

    public static UserAddedDBDto mapToCreatedUser(User user) {
        UserAddedDBDto userAddedDBDto = new UserAddedDBDto();

        userAddedDBDto.setId(user.getId());
        userAddedDBDto.setLogin(user.getLogin());
        userAddedDBDto.setName(user.getName());
        userAddedDBDto.setBirthday(user.getBirthday());
        userAddedDBDto.setEmail(user.getEmail());

        return userAddedDBDto;
    }

    public static LikedUserDto mapToUserLikedDto(User user) {
        LikedUserDto likedUserDto = new LikedUserDto();

        likedUserDto.setId(user.getId());
        likedUserDto.setName(user.getName());

        return likedUserDto;
    }
}
