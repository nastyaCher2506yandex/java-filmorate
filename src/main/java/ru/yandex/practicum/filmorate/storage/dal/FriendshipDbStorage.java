package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Friendship;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.FriendshipStorage;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/*дружба должна стать односторонней. Теперь, если пользователь отправляет заявку в друзья,
он добавляет другого человека в свой список друзей, но сам в его список не попадает.*/
@Repository
public class FriendshipDbStorage extends BaseRepository<Friendship> implements FriendshipStorage {

    private final UserStorage userStorage;


    public FriendshipDbStorage(JdbcClient jdbcClient, RowMapper<Friendship> mapper, @Qualifier("userDbStorage") UserStorage userStorage) {
        super(jdbcClient, mapper);
        this.userStorage = userStorage;
    }

    //реализация односторонней дружбы
    @Override
    public void addFriend(long idUser, long idFriend) {
        Optional<User> user = userStorage.findByIdUser(idUser);
        Optional<User> userFriend = userStorage.findByIdUser(idFriend);

        if (user.isEmpty() || userFriend.isEmpty()) {
            throw new NotFoundException("пользователь(и) не на найден(ы)");
        }

        String query = "INSERT INTO friendship (id_user_1,id_user_2,status) VALUES (?,?,?)";

        insertWithoutID(query,
                user.get().getId(),
                userFriend.get().getId(),
                "подтверждённая");
    }

    @Override
    public void removeFriend(long idUser, long idFriend) {
        Optional<User> user = userStorage.findByIdUser(idUser);
        Optional<User> userFriend = userStorage.findByIdUser(idFriend);

        if (user.isEmpty() || userFriend.isEmpty()) {
            throw new NotFoundException("пользователь(и) не на найден(ы)");
        }

        String query = "DELETE FROM friendship WHERE id_user_1 = ? AND id_user_2 = ?";
        delete(query, idUser, idFriend);
    }

    @Override
    public Collection<User> findListFriendsUser(long idUser) {
        String query = "SELECT u.id AS user_id, " +
                "u.login AS user_login, " +
                "u.name AS user_name, " +
                "u.email AS user_email, " +
                "u.birthday AS user_birthday, " +
                "f.id AS friend_id, " +
                "f.login AS friend_login, " +
                "f.name AS friend_name, " +
                "f.email AS friend_email, " +
                "f.birthday AS friend_birthday, " +
                "fs.status AS friend_status " +
                "FROM users AS u " +
                "LEFT JOIN friendship AS fs ON fs.id_user_1 = u.id " +
                "LEFT JOIN users AS f ON fs.id_user_2 = f.id " +
                "WHERE id_user_1 = ? " +
                "ORDER BY u.id;";

        List<Friendship> friendshipsUser = findMany(query,idUser);

        return friendshipsUser.stream()
                .map(Friendship::getUser2)
                .toList();
    }

    @Override
    public Collection<User> findCommonFriends(long idUser, long idOtherUser) {
        Collection<User> friendsUser = findListFriendsUser(idUser);
        Collection<User> friendsOtherUser = findListFriendsUser(idOtherUser);

        return friendsUser.stream()
                .filter(friendsOtherUser::contains)
                .toList();
    }
}
