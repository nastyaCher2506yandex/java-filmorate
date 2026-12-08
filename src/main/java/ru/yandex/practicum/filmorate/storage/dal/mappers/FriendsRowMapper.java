package ru.yandex.practicum.filmorate.storage.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Friendship;
import ru.yandex.practicum.filmorate.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

@Component
public class FriendsRowMapper implements RowMapper<Friendship> {

    @Override
    public Friendship mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        Friendship friendship = new Friendship();

        long idUser = resultSet.getLong("user_id");
        long idFriend = resultSet.getLong("friend_id");

        String loginUser = resultSet.getString("user_login");
        String loginFriend = resultSet.getString("friend_login");

        String nameUser = resultSet.getString("user_name");
        String nameFriend = resultSet.getString("friend_name");

        String emailUser = resultSet.getString("user_email");
        String emailFriend = resultSet.getString("friend_email");

        LocalDate birthdayUser = resultSet.getObject("user_birthday",LocalDate.class);
        LocalDate birthdayFriend = resultSet.getObject("friend_birthday",LocalDate.class);

        User user = new User();
        User friend = new User();

        user.setId(idUser);
        user.setLogin(loginUser);
        user.setName(nameUser);
        user.setEmail(emailUser);
        user.setBirthday(birthdayUser);

        friend.setId(idFriend);
        friend.setLogin(loginFriend);
        friend.setName(nameFriend);
        friend.setEmail(emailFriend);
        friend.setBirthday(birthdayFriend);

        friendship.setUser1(user);
        friendship.setUser2(friend);
        friendship.setStatusFriendship(resultSet.getString("status").equals("подтверждённая"));

        return friendship;
    }
}
