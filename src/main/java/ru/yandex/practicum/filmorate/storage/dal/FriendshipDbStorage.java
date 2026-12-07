package ru.yandex.practicum.filmorate.storage.dal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Friendship;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/*дружба должна стать односторонней. Теперь, если пользователь отправляет заявку в друзья,
он добавляет другого человека в свой список друзей, но сам в его список не попадает.*/
@Repository
public class FriendshipDbStorage extends BaseRepository<Friendship> {

    private final UserStorage userStorage;

    public FriendshipDbStorage(JdbcClient jdbcClient, RowMapper<Friendship> mapper, @Qualifier("userDbStorage") UserStorage userStorage) {
        super(jdbcClient, mapper);
        this.userStorage = userStorage;
    }

    //реализация односторонней дружбы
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

    public boolean removeFriend(long idUser, long idFriend) {
        Optional<User> user = userStorage.findByIdUser(idUser);
        Optional<User> userFriend = userStorage.findByIdUser(idFriend);

        if (user.isEmpty() || userFriend.isEmpty()) {
            throw new NotFoundException("пользователь(и) не на найден(ы)");
        }

        String query = "DELETE FROM friendship WHERE id_user_1 = ? AND id_user_2 = ?";
        return delete(query, idUser,idFriend);
    }

    public Collection<User> findListFriendsUser(long idUser) {
        String query = "SELECT * FROM friendship WHERE id_user_1 = ?";

        List<Friendship> friendshipsUser = findMany(query,idUser);

        return friendshipsUser.stream()
                .map(Friendship::getUser2)
                .toList();
    }

    public Collection<User> findCommonFriends(long idUser, long idOtherUser) {
        Collection<User> friendsUser = findListFriendsUser(idUser);
        Collection<User> friendsOtherUser = findListFriendsUser(idOtherUser);

        return friendsUser.stream()
                .filter(friendsOtherUser::contains)
                .toList();
    }
}
