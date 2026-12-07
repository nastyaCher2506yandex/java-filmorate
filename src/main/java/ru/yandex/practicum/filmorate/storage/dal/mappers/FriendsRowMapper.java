package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Friendship;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Component
public class FriendsRowMapper implements RowMapper<Friendship> {

    private final UserStorage userStorage;

    FriendsRowMapper(@Qualifier("userDbStorage") UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    @Override
    public Friendship mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        Friendship friendship = new Friendship();

        long idUser = resultSet.getLong("id_user_1");
        long idFriend = resultSet.getLong("id_user_2");

        Optional<User> user = userStorage.findByIdUser(idUser);
        Optional<User> userFriend = userStorage.findByIdUser(idFriend);

        if (user.isEmpty() || userFriend.isEmpty()) {
            throw new NotFoundException("пользователь(и) не на найден(ы)");
        }

        friendship.setUser1(user.get());
        friendship.setUser2(userFriend.get());

        friendship.setStatusFriendship(resultSet.getString("status").equals("подтверждённая"));

        return friendship;
    }
}
